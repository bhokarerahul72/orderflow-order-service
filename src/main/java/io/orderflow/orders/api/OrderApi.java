package io.orderflow.orders.api;

import io.orderflow.orders.domain.OrderStatus;
import io.orderflow.orders.persistence.OrderEntity;
import io.orderflow.orders.service.OrderApplicationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderApi {
    private final OrderApplicationService service;
    public OrderApi(OrderApplicationService service) { this.service=service; }
    @PostMapping
    public ResponseEntity<OrderView> create(@Valid @RequestBody CreateOrderRequest request,
                                             @RequestHeader(value="Idempotency-Key", required=false) String idempotencyKey) {
        OrderEntity order=service.create(request,idempotencyKey);
        return ResponseEntity.created(java.net.URI.create("/api/v1/orders/"+order.getId())).body(OrderView.from(order));
    }
    @GetMapping
    public List<OrderView> list() { return service.list().stream().map(OrderView::from).toList(); }
    @GetMapping("/{id}")
    public OrderView get(@PathVariable UUID id) { return OrderView.from(service.get(id)); }
    public record CreateOrderRequest(@NotBlank String customerId, @NotEmpty List<@Valid ItemRequest> items) { }
    public record ItemRequest(@NotBlank String productId, @Positive int quantity) { }
    public record ItemView(String productId,int quantity) { }
    public record OrderView(UUID id,String customerId,OrderStatus status,String rejectionCode,Instant createdAt,Instant updatedAt,List<ItemView> items) {
        static OrderView from(OrderEntity o) { return new OrderView(o.getId(),o.getCustomerId(),o.getStatus(),o.getRejectionCode(),o.getCreatedAt(),o.getUpdatedAt(),o.getItems().stream().map(i->new ItemView(i.getProductId(),i.getQuantity())).toList()); }
    }
}
