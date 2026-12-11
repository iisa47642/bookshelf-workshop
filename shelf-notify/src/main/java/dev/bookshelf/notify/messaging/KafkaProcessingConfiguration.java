package dev.bookshelf.notify.messaging;

import org.springframework.kafka.listener.DefaultErrorHandler;

public class KafkaProcessingConfiguration {

    // TODO 6.2. Настрой повтор с паузой для временной ошибки обработки записи.
    public DefaultErrorHandler kafkaErrorHandler() {
        throw new UnsupportedOperationException("TODO 6.2 · kafkaErrorHandler");
    }
}
