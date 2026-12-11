package dev.bookshelf.notify.subscription;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class SubscriptionService {

    public enum Cancellation {
        DONE, ALREADY_NOTIFIED, NOT_FOUND
    }

    private final SubscriptionRepository subscriptions;

    public SubscriptionService(SubscriptionRepository subscriptions) {
        this.subscriptions = subscriptions;
    }

    public Optional<SubscriptionView> subscribe(String readerCode, long bookId) {
        return subscriptions.insertActive(readerCode.strip(), bookId);
    }

    @Transactional
    public Cancellation cancel(long id) {
        // TODO 2.4. Сначала cancelActive. Если изменено 0 строк, вызови findStatus.
        throw new UnsupportedOperationException("TODO 2.4 · cancel");
    }
}
