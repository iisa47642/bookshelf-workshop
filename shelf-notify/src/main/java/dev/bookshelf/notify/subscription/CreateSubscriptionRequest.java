package dev.bookshelf.notify.subscription;

// TODO 2.4. Опиши ограничения на код читателя и номер книги.
public record CreateSubscriptionRequest(String readerCode, Long bookId) {
}
