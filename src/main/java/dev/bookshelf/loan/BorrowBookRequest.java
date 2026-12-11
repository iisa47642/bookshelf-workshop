package dev.bookshelf.loan;

// TODO 4. Для выдачи нужно имя читателя длиной от 1 до 80 символов.
public record BorrowBookRequest(Long bookId, String borrower) {
}
