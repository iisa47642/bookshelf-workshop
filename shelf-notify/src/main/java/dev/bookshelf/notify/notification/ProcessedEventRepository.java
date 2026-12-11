package dev.bookshelf.notify.notification;

import java.time.Instant;
import java.util.UUID;

public interface ProcessedEventRepository {
    // TODO 3.3. Подключи Spring Data JDBC. Верни число добавленных строк.
    int registerIfNew(UUID eventId, long loanId, long bookId, Instant occurredAt);
}
