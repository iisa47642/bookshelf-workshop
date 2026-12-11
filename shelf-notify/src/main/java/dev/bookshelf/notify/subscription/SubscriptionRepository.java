package dev.bookshelf.notify.subscription;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class SubscriptionRepository {

    private final JdbcClient jdbc;

    public SubscriptionRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<SubscriptionView> insertActive(String readerCode, long bookId) {
        // TODO 2.2. INSERT ... RETURNING id, reader_code, book_id, status.
        // При конфликте активной пары верни Optional.empty().
        throw new UnsupportedOperationException("TODO 2.2 · insertActive");
    }

    public int cancelActive(long id) {
        // TODO 2.3. Измени только ACTIVE-строку и верни число изменённых строк.
        throw new UnsupportedOperationException("TODO 2.3 · cancelActive");
    }

    public Optional<SubscriptionStatus> findStatus(long id) {
        // TODO 2.3. Прочитай status по id и преобразуй строку в SubscriptionStatus.
        throw new UnsupportedOperationException("TODO 2.3 · findStatus");
    }
}
