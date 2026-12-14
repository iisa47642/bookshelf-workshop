package dev.bookshelf.notify.messaging;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;

public class LoanEventListener {

    // TODO 1.1. Покажи в консоли возврат, который пришёл от полки.
    @KafkaListener(topics = "${shelf.kafka.loan-topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void onMessage(ConsumerRecord<String, String> record) {
        // TODO 3.5. Передай запись декодеру и направь возврат в сервис.
        // TODO 6.2. Отдели ошибки входных данных от сбоев записи в БД.
        throw new UnsupportedOperationException("TODO 1.1 · onMessage");
    }
}
