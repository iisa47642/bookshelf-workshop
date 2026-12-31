package dev.bookshelf.book.dto;

// TODO CRUD-3. Добавь необязательный readerId. Сохрани возможность выдачи по имени.
public record BorrowBookRequest(Long bookId, Long readerId, String borrower) {
}
