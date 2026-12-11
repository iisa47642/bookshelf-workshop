package dev.bookshelf.outbox;

import java.time.Instant;
import java.util.UUID;

// DTO сообщения Kafka, которое читает shelf-notify.
public record LoanEvent(UUID eventId, String type, long loanId, long bookId, Instant occurredAt) {
}
