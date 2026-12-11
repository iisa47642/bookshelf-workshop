package dev.bookshelf.notify.messaging;

public class InvalidLoanEventException extends RuntimeException {

    public InvalidLoanEventException(String message) {
        super(message);
    }

    public InvalidLoanEventException(String message, Throwable cause) {
        super(message, cause);
    }
}
