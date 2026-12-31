package dev.bookshelf.book.exception;

public class CardNumberAlreadyExistsException extends RuntimeException{
    public CardNumberAlreadyExistsException(String message) {
        super(message);
    }
}
