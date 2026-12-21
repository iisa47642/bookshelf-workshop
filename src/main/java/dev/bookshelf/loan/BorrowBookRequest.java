package dev.bookshelf.loan;

// TODO CRUD-3. Добавь необязательный readerId. Сохрани возможность выдачи по имени.
public record BorrowBookRequest(Long bookId, String borrower) {
}
