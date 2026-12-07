package dev.bookshelf.loan;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;

@Table("loans")
public record Loan(@Id Long id, long bookId, String borrower, LocalDate borrowedOn,
                   LocalDate dueOn, LocalDate returnedOn) {
}
