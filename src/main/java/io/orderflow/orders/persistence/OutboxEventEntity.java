package io.orderflow.orders.persistence;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="outbox_events")
public class OutboxEventEntity {
    @Id private UUID eventId;
    @Column(nullable=false, length=120) private String topic;
    @Column(name="aggregate_id", nullable=false, length=100) private String aggregateId;
    @Column(name="event_type", nullable=false, length=100) private String eventType;
    @Column(name="correlation_id", nullable=false, length=100) private String correlationId;
    @Column(nullable=false, columnDefinition="text") private String payload;
    @Column(name="occurred_at", nullable=false) private Instant occurredAt;
    @Column(name="published_at") private Instant publishedAt;
    @Column(nullable=false) private int attempts;
    protected OutboxEventEntity() { }
    public OutboxEventEntity(UUID id,String topic,String aggregateId,String type,String correlationId,String payload,Instant at) {
        this.eventId=id; this.topic=topic; this.aggregateId=aggregateId; this.eventType=type; this.correlationId=correlationId; this.payload=payload; this.occurredAt=at;
    }
    public void markPublished(Instant at) { publishedAt=at; }
    public void incrementAttempts() { attempts++; }
    public UUID getEventId(){return eventId;} public String getTopic(){return topic;} public String getAggregateId(){return aggregateId;}
    public String getEventType(){return eventType;} public String getCorrelationId(){return correlationId;} public String getPayload(){return payload;} public int getAttempts(){return attempts;}
}
