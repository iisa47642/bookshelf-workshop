package dev.bookshelf.outbox;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class OutboxRepository {

    private final JdbcClient jdbc;

    public OutboxRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void append(LoanEvent event) {
        // TODO 4.2. Сохрани поля факта в outbox_events, sent_at пока NULL.
        throw new UnsupportedOperationException("TODO 4.2 · append");
    }

    public List<LoanEvent> findPending(int limit) {
        // TODO 5.1. Верни одну партию ожидающих событий в устойчивом порядке.
        throw new UnsupportedOperationException("TODO 5.1 · findPending");
    }

    public void markSent(UUID eventId) {
        // TODO 5.1. Отметь только эту ожидающую строку после подтверждения Kafka.
        throw new UnsupportedOperationException("TODO 5.1 · markSent");
    }
}
