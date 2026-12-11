package dev.bookshelf.notify.notification;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class NotificationFeed {

    private final JdbcClient jdbc;

    public NotificationFeed(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<NotificationView> forReader(String readerCode) {
        // TODO 3.6. Соедини notifications, subscriptions и processed_events.
        // Верни уведомления выбранного читателя по возрастанию n.id.
        throw new UnsupportedOperationException("TODO 3.6 · forReader");
    }
}
