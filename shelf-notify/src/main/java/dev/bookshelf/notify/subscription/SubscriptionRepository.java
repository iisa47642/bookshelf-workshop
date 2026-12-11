package dev.bookshelf.notify.subscription;

import java.util.Optional;

public interface SubscriptionRepository {
    // TODO 2.2. Подключи CrudRepository<Subscription, Long> и задай запросы.

    Optional<Subscription> insertActive(String readerCode, long bookId);

    int cancelActive(long id);
}
