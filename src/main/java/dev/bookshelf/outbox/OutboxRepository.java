package dev.bookshelf.outbox;

import java.time.Instant;
import java.util.UUID;

public interface OutboxRepository {
    // TODO 4.2. Подключи Spring Data JDBC и задай SQL для новой строки outbox.
    int append(UUID eventId, String type, long loanId, long bookId, Instant occurredAt);

    // TODO 5.1. Добавь методы чтения партии и отметки отправки вместе с их SQL.
    // List<OutboxEvent> findPending(int limit)
    // int markSent(UUID eventId)
}
