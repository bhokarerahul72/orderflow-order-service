package io.orderflow.orders.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.orderflow.orders.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class InventoryOutcomeListener {
    private final ObjectMapper mapper; private final OrderRepository orders; private final ProcessedEventRepository processed;
    public InventoryOutcomeListener(ObjectMapper mapper,OrderRepository orders,ProcessedEventRepository processed) { this.mapper=mapper; this.orders=orders; this.processed=processed; }
    @KafkaListener(topics="${orderflow.topics.inventory-events}",groupId="order-service")
    @Transactional
    public void onMessage(String raw) throws Exception {
        JsonNode event=mapper.readTree(raw); UUID eventId=UUID.fromString(event.path("eventId").asText());
        if (processed.existsById(eventId)) return;
        UUID orderId=UUID.fromString(event.path("aggregateId").asText());
        var order=orders.findById(orderId).orElse(null);
        String type=event.path("eventType").asText();
        if (order!=null) {
            if ("InventoryReserved".equals(type)) order.confirm(Instant.now());
            else if ("InventoryRejected".equals(type)) order.reject(event.path("payload").path("reasonCode").asText("INSUFFICIENT_STOCK"),Instant.now());
        }
        processed.save(new ProcessedEventEntity(eventId,Instant.now()));
    }
}
