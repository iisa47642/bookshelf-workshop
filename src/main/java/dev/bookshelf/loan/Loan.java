package dev.bookshelf.loan;

import java.time.LocalDate;

// TODO 4. Свяжи запись с таблицей loans.
public record Loan(Long id, long bookId, String borrower, LocalDate borrowedOn,
                   LocalDate dueOn, LocalDate returnedOn) {
}
