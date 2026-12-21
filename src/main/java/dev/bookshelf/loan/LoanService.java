package dev.bookshelf.loan;

import dev.bookshelf.book.BookService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class LoanService {

    private final LoanRepository loanRepository;

    private final BookService bookService;

    public LoanService(LoanRepository loanRepository, BookService bookService) {
        this.loanRepository = loanRepository;
        this.bookService = bookService;
    }

    @Transactional
    public Loan borrow(Long bookId, String borrower) {
        Loan currentLoan = loanRepository.save(
                new Loan(null, bookId, borrower, LocalDate.now(),
                        LocalDate.now().plusDays(14), null)
        );
        bookService.decreaseCopies(bookId);
        return currentLoan;
    }

    @Transactional
    public List<Loan> openLoans() {
        return loanRepository.findOpen();
    }

    public Loan borrowForReader(long bookId, long readerId) {
        throw new UnsupportedOperationException("TODO CRUD-3 · borrowForReader");
    }

    public List<Loan> byReader(long readerId) {
        throw new UnsupportedOperationException("TODO CRUD-3 · byReader");
    }

    // TODO CRUD-3. При повторном возврате остаток увеличивается только один раз.
    public void giveBack(Long loanId) {
        loanRepository.giveBack(loanId, LocalDate.now());
        Long bookId = loanRepository.getBookId(loanId);
        bookService.increaseCopies(bookId);
    }
}
