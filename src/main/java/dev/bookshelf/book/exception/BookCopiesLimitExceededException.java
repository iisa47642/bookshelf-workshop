package dev.bookshelf.book.exception;

public class BookCopiesLimitExceededException extends RuntimeException{
    public BookCopiesLimitExceededException(String message) {
        super(message);
    }
}
