package dev.bookshelf.notify.notification;

import dev.bookshelf.notify.messaging.LoanEvent;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationRepository {

    private final JdbcClient jdbc;

    public NotificationRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void notifyWaiting(LoanEvent event) {
        // TODO 3.4. UPDATE открытых подписок этой книги с RETURNING id,
        // затем INSERT уведомлений только для возвращённых id.
        throw new UnsupportedOperationException("TODO 3.4 · notifyWaiting");
    }
}
