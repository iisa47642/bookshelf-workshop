package dev.bookshelf.notify.notification;

import dev.bookshelf.notify.messaging.LoanEvent;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ProcessedEventRepository {

    private final JdbcClient jdbc;

    public ProcessedEventRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public boolean registerIfNew(LoanEvent event) {
        // TODO 3.3. INSERT ... ON CONFLICT (event_id) DO NOTHING.
        // Верни true, только если INSERT добавил одну строку.
        throw new UnsupportedOperationException("TODO 3.3 · registerIfNew");
    }
}
