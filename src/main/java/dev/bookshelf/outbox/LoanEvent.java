package dev.bookshelf.outbox;

import java.time.Instant;
import java.util.UUID;

public record LoanEvent(UUID eventId, String type, long loanId, long bookId, Instant occurredAt) {

    public static LoanEvent returned(long loanId, long bookId) {
        return new LoanEvent(UUID.randomUUID(), "LoanReturned", loanId, bookId, Instant.now());
    }
}
