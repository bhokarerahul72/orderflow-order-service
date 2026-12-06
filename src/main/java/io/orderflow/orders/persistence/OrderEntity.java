package io.orderflow.orders.persistence;

import io.orderflow.orders.domain.OrderStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class OrderEntity {
    @Id private UUID id;
    @Column(name = "customer_id", nullable = false, length = 100) private String customerId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 32) private OrderStatus status;
    @Column(name = "rejection_code", length = 80) private String rejectionCode;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @Version private long version;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderLineEntity> items = new ArrayList<>();

    protected OrderEntity() { }
    public OrderEntity(UUID id, String customerId, Instant now) {
        this.id = id; this.customerId = customerId; this.status = OrderStatus.PENDING_INVENTORY;
        this.createdAt = now; this.updatedAt = now;
    }
    public void addItem(String productId, int quantity) { items.add(new OrderLineEntity(UUID.randomUUID(), this, productId, quantity)); }
    public void confirm(Instant now) { if (status == OrderStatus.PENDING_INVENTORY) { status = OrderStatus.CONFIRMED; updatedAt = now; } }
    public void reject(String code, Instant now) { if (status == OrderStatus.PENDING_INVENTORY) { status = OrderStatus.REJECTED; rejectionCode = code; updatedAt = now; } }
    public UUID getId() { return id; }
    public String getCustomerId() { return customerId; }
    public OrderStatus getStatus() { return status; }
    public String getRejectionCode() { return rejectionCode; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<OrderLineEntity> getItems() { return items; }
}
