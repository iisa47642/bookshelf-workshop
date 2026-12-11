package dev.bookshelf.notify.notification;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface NotificationRepository {
    // TODO 3.4. Подключи Spring Data JDBC и задай SQL для обеих операций.

    int notifyWaiting(UUID eventId, long bookId, Instant occurredAt);

    List<NotificationView> findForReader(String readerCode);
}
