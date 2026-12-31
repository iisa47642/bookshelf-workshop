package dev.bookshelf.book.exception;

public class BookConcurrentModificationException extends RuntimeException {
    public BookConcurrentModificationException(String message) {
        super(message);
    }
}
