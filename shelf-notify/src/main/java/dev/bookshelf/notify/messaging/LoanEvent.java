package dev.bookshelf.notify.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LoanEvent(UUID eventId, String type, long loanId, long bookId, Instant occurredAt) {
}
