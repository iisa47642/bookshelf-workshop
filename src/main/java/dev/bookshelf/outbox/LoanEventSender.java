package dev.bookshelf.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class LoanEventSender {

    private static final Logger log = LoggerFactory.getLogger(LoanEventSender.class);
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    public LoanEventSender(KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    public void send(LoanEvent event) {
        String key = Long.toString(event.loanId());
        String value = json.writeValueAsString(event);
        try {
            var result = kafka.send("bookshelf.loans.v1", key, value).get(10, TimeUnit.SECONDS);
            var position = result.getRecordMetadata();
            log.info("Отправлено eventId={} partition={} offset={}",
                    event.eventId(), position.partition(), position.offset());
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Отправка прервана", error);
        } catch (ExecutionException | TimeoutException error) {
            throw new IllegalStateException("Нет подтверждения записи в Kafka", error);
        }
    }
}
