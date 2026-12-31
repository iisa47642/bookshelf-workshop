package dev.bookshelf.book.service;

import dev.bookshelf.book.entity.Loan;
import dev.bookshelf.book.exception.BookConcurrentModificationException;
import dev.bookshelf.book.repository.LoanRepository;
import dev.bookshelf.book.validator.BookValidatorService;
import dev.bookshelf.book.validator.BorrowValidatorService;
import dev.bookshelf.book.validator.ReaderValidatorService;
import dev.bookshelf.book.validator.ReleaseValidatorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ConcurrentModificationException;
import java.util.List;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookService bookService;
    private final BorrowValidatorService borrowValidatorService;
    private final ReleaseValidatorService releaseValidatorService;

    public LoanService(LoanRepository loanRepository, BookService bookService, BorrowValidatorService borrowValidatorService, ReleaseValidatorService releaseValidatorService) {
        this.loanRepository = loanRepository;
        this.bookService = bookService;
        this.borrowValidatorService = borrowValidatorService;
        this.releaseValidatorService = releaseValidatorService;
    }

    @Transactional
    public Loan borrow(Long bookId, Long readerId, String borrower) {
        borrowValidatorService.validate(bookId, readerId, borrower);
        Loan currentLoan = loanRepository.save(
                new Loan(null, readerId, bookId, borrower, LocalDate.now(),
                        LocalDate.now().plusDays(14), null)
        );
        if (bookService.decreaseCopies(bookId) == 0){
            throw new BookConcurrentModificationException("Произошло конкурентное обновление количества экземпляров книги");
        };
        return currentLoan;
    }

    @Transactional
    public List<Loan> openLoans() {
        return loanRepository.findOpen();
    }

    public Loan borrowForReader(long bookId, long readerId) {
        throw new UnsupportedOperationException("TODO CRUD-3 · borrowForReader");
    }

    public List<Loan> byReader(Long readerId) {
        borrowValidatorService.validate(null, readerId, null);
        return loanRepository.findLoansById(readerId);
    }

    @Transactional
    // TODO CRUD-3. При повторном возврате остаток увеличивается только один раз.
    public void giveBack(Long loanId) {
        loanRepository.lockForUpdate(loanId);
        releaseValidatorService.validate(loanId);
        loanRepository.giveBack(loanId, LocalDate.now());
        Long bookId = loanRepository.getBookId(loanId);
        bookService.increaseCopies(bookId);
    }
}
