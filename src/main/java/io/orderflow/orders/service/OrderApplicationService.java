package io.orderflow.orders.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.orderflow.orders.api.OrderApi.CreateOrderRequest;
import io.orderflow.orders.domain.OrderStatus;
import io.orderflow.orders.persistence.*;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderApplicationService {
    private final OrderRepository orders; private final OutboxRepository outbox; private final ObjectMapper mapper; private final IdempotencyRecordRepository idempotency;
    private final String orderTopic;
    public OrderApplicationService(OrderRepository orders,OutboxRepository outbox,ObjectMapper mapper,IdempotencyRecordRepository idempotency,
                                  @Value("${orderflow.topics.order-events}") String orderTopic) {
        this.orders=orders; this.outbox=outbox; this.mapper=mapper; this.idempotency=idempotency; this.orderTopic=orderTopic;
    }
    @Transactional
    public OrderEntity create(CreateOrderRequest request,String idempotencyKey) {
        String key=idempotencyKey==null||idempotencyKey.isBlank()?null:idempotencyKey.trim();
        String requestHash=hash(request);
        if(key!=null){
            if(key.length()>200) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Idempotency-Key must be at most 200 characters");
            var previous=idempotency.findById(key);
            if(previous.isPresent()){
                if(!previous.get().getRequestHash().equals(requestHash)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Idempotency-Key was already used with a different request");
                return get(previous.get().getOrderId());
            }
        }
        Instant now=Instant.now(); UUID id=UUID.randomUUID();
        OrderEntity order=new OrderEntity(id,request.customerId(),now);
        request.items().forEach(i->order.addItem(i.productId(),i.quantity()));
        orders.save(order);
        if(key!=null) idempotency.save(new IdempotencyRecordEntity(key,requestHash,id));
        UUID eventId=UUID.randomUUID(); String correlationId=id.toString();
        var event=new EventEnvelope(eventId,"OrderCreated",1,now,correlationId,id.toString(),
                new OrderCreatedPayload(id,request.customerId(),request.items().stream().map(i->new OrderLine(i.productId(),i.quantity())).toList()));
        try { outbox.save(new OutboxEventEntity(eventId,orderTopic,id.toString(),event.eventType(),correlationId,mapper.writeValueAsString(event),now)); }
        catch (JsonProcessingException e) { throw new IllegalStateException("Could not serialize order event",e); }
        return order;
    }
    private String hash(CreateOrderRequest request) {
        try { byte[] digest=MessageDigest.getInstance("SHA-256").digest(mapper.writeValueAsBytes(request)); return java.util.HexFormat.of().formatHex(digest); }
        catch(Exception e){throw new IllegalStateException("Could not fingerprint order request",e);}
    }
    @Transactional(readOnly=true) public List<OrderEntity> list() { return orders.findAll().stream().sorted((a,b)->b.getCreatedAt().compareTo(a.getCreatedAt())).toList(); }
    @Transactional(readOnly=true) public OrderEntity get(UUID id) { return orders.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found")); }
    public record EventEnvelope(UUID eventId,String eventType,int schemaVersion,Instant occurredAt,String correlationId,String aggregateId,Object payload) { }
    public record OrderCreatedPayload(UUID orderId,String customerId,List<OrderLine> items) { }
    public record OrderLine(String productId,int quantity) { }
}
