package dev.bookshelf.loan;

public record BorrowBookRequest(Long bookId, String borrower) {
}
