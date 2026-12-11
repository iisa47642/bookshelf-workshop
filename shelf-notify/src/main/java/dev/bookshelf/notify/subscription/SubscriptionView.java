package dev.bookshelf.notify.subscription;

public record SubscriptionView(long id, String readerCode, long bookId, SubscriptionStatus status) {
}
