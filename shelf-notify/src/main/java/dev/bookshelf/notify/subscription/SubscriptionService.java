package dev.bookshelf.notify.subscription;

import java.util.Optional;

public class SubscriptionService {

    public enum Cancellation {
        DONE, ALREADY_NOTIFIED, NOT_FOUND
    }

    // TODO 2.3. Свяжи сервис с репозиторием и определи границы транзакций.
    public Optional<SubscriptionView> subscribe(String readerCode, long bookId) {
        throw new UnsupportedOperationException("TODO 2.3 · subscribe");
    }

    public Cancellation cancel(long id) {
        throw new UnsupportedOperationException("TODO 2.3 · cancel");
    }
}
