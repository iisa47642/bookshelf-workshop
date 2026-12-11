package dev.bookshelf.notify.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class UnfinishedExerciseAdvice {

    @ExceptionHandler(UnsupportedOperationException.class)
    ProblemDetail unfinished(UnsupportedOperationException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_IMPLEMENTED, error.getMessage());
    }
}
