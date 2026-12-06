package io.orderflow.orders.persistence;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "order_items")
public class OrderLineEntity {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "order_id") private OrderEntity order;
    @Column(name = "product_id", nullable = false, length = 100) private String productId;
    @Column(nullable = false) private int quantity;
    protected OrderLineEntity() { }
    OrderLineEntity(UUID id, OrderEntity order, String productId, int quantity) { this.id=id; this.order=order; this.productId=productId; this.quantity=quantity; }
    public String getProductId() { return productId; }
    public int getQuantity() { return quantity; }
}
