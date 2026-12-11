package dev.bookshelf.notify.notification;

import java.util.UUID;

public record NotificationView(long id, long bookId, long loanId, UUID eventId) {
}
