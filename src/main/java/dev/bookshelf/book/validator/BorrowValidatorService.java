package dev.bookshelf.book.validator;

import dev.bookshelf.book.entity.Book;
import dev.bookshelf.book.exception.BookCopiesLimitExceededException;
import dev.bookshelf.book.repository.BookRepository;
import org.springframework.stereotype.Service;

@Service
public class BorrowValidatorService {

    private final LoanValidatorService loanValidatorService;
    private final BookValidatorService bookValidatorService;
    private final ReaderValidatorService readerValidatorService;
    private final BookRepository bookRepository;

    public BorrowValidatorService(LoanValidatorService loanValidatorService, BookValidatorService bookValidatorService, ReaderValidatorService readerValidatorService, BookRepository bookRepository) {
        this.loanValidatorService = loanValidatorService;
        this.bookValidatorService = bookValidatorService;
        this.readerValidatorService = readerValidatorService;
        this.bookRepository = bookRepository;
    }

    public void validate(Long bookId, Long readerId, String borrower){
        loanValidatorService.validate(readerId, borrower);
        bookValidatorService.validate(bookId, null);
        if (bookId!=null && !isBookLeft(bookId)){
            throw new BookCopiesLimitExceededException("Невозможно совершить выдачу, экземпляры книги закончились");
        };
        readerValidatorService.validate(readerId);
    }

    private boolean isBookLeft(Long bookId){
        Book currentBook = bookRepository.findBookById(bookId);
        return currentBook.getAvailableCopies() > 0;
    }
}
