package dev.bookshelf.book.errors;

public class CardNumberAlreadyExistsException extends RuntimeException{
    public CardNumberAlreadyExistsException(String message) {
        super(message);
    }
}
