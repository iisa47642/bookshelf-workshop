package dev.bookshelf.book.errors;

public class ReaderNotFoundException extends RuntimeException{
    public ReaderNotFoundException(String message) {
        super(message);
    }
}
