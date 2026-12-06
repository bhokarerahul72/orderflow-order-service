package io.orderflow.orders.persistence;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name="idempotency_records")
public class IdempotencyRecordEntity {
    @Id @Column(length=200) private String key;
    @Column(name="request_hash",nullable=false,length=64) private String requestHash;
    @Column(name="order_id",nullable=false) private UUID orderId;
    protected IdempotencyRecordEntity() { }
    public IdempotencyRecordEntity(String key,String requestHash,UUID orderId){this.key=key;this.requestHash=requestHash;this.orderId=orderId;}
    public String getRequestHash(){return requestHash;} public UUID getOrderId(){return orderId;}
}
