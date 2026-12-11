package dev.bookshelf.notify.messaging;

import dev.bookshelf.notify.notification.ReturnNotificationService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class LoanEventListener {

    private static final Logger log = LoggerFactory.getLogger(LoanEventListener.class);
    private final LoanEventDecoder decoder;
    private final ReturnNotificationService notifications;
    private final InvalidEventPublisher rejected;

    public LoanEventListener(LoanEventDecoder decoder, ReturnNotificationService notifications,
                             InvalidEventPublisher rejected) {
        this.decoder = decoder;
        this.notifications = notifications;
        this.rejected = rejected;
    }

    @KafkaListener(topics = "${shelf.kafka.loan-topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void onMessage(ConsumerRecord<String, String> record) {
        log.info("Получено {}[{}] offset={} key={}",
                record.topic(), record.partition(), record.offset(), record.key());
        LoanEvent event;
        try {
            event = decoder.decode(record.key(), record.value());
        } catch (InvalidLoanEventException error) {
            rejected.publish(record, error.getMessage());
            return;
        }
        dispatch(event);
    }

    private void dispatch(LoanEvent event) {
        if ("LoanBorrowed".equals(event.type())) {
            log.info("Прочитана выдача loanId={} bookId={}", event.loanId(), event.bookId());
            return;
        }
        // TODO 3.2. Для проверенного LoanReturned замени throw вызовом notifications.apply(event).
        // Позволь ошибке БД выйти из listener.
        throw new UnsupportedOperationException("TODO 3.2 · dispatch");
    }
}
