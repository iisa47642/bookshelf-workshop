package dev.bookshelf.notify.messaging;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class InvalidEventPublisher {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    public InvalidEventPublisher(KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    public void publish(ConsumerRecord<String, String> record, String reason) {
        // TODO 6.1. Собери RejectedRecord, отправь его в bookshelf.loans.dlt.v1
        // и дождись подтверждения. При ошибке отправки пробрось исключение.
        throw new UnsupportedOperationException("TODO 6.1 · publish");
    }
}
