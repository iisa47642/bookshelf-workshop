package dev.bookshelf.notify.messaging;

import org.apache.kafka.clients.consumer.ConsumerRecord;

public class InvalidEventPublisher {

    // TODO 6.1. Сформируй RejectedRecord и дождись подтверждения публикации в DLT.
    public void publish(ConsumerRecord<String, String> record, String reason) {
        throw new UnsupportedOperationException("TODO 6.1 · publish");
    }
}
