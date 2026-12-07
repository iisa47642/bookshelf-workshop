package dev.bookshelf.loan;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BorrowBookRequest(@NotBlank @Size(max = 80) String borrower) {
}
