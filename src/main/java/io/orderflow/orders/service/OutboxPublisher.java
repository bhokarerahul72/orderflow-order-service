package io.orderflow.orders.service;

import io.orderflow.orders.persistence.OutboxRepository;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxPublisher {
    private static final Logger log=LoggerFactory.getLogger(OutboxPublisher.class);
    private final OutboxRepository outbox; private final KafkaTemplate<String,String> kafka;
    public OutboxPublisher(OutboxRepository outbox,KafkaTemplate<String,String> kafka) { this.outbox=outbox; this.kafka=kafka; }
    @Scheduled(fixedDelayString="${orderflow.outbox.poll-ms:1000}")
    @Transactional
    public void publish() {
        for (var event:outbox.findTop50ByPublishedAtIsNullOrderByOccurredAtAsc()) {
            try {
                kafka.send(event.getTopic(),event.getAggregateId(),event.getPayload()).get();
                event.markPublished(Instant.now());
            } catch (Exception ex) {
                event.incrementAttempts(); log.warn("Outbox publish failed eventId={} attempt={}",event.getEventId(),event.getAttempts(),ex);
                break;
            }
        }
    }
}
