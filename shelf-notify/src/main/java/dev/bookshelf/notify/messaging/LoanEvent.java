package dev.bookshelf.notify.messaging;

import java.time.Instant;
import java.util.UUID;

// DTO сообщения Kafka. TODO 6.3. Разреши новые необязательные поля JSON.
public record LoanEvent(UUID eventId, String type, long loanId, long bookId, Instant occurredAt) {
}
