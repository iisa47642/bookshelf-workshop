package dev.bookshelf.loan;

import dev.bookshelf.book.BookRepository;
import dev.bookshelf.error.ConflictException;
import dev.bookshelf.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class LoanService {

    private static final int LOAN_DAYS = 14;

    private final BookRepository books;
    private final LoanRepository loans;
    private final Clock clock;

    public LoanService(BookRepository books, LoanRepository loans, Clock clock) {
        this.books = books;
        this.loans = loans;
        this.clock = clock;
    }

    @Transactional
    public Loan borrow(long bookId, String borrower) {
        if (books.takeOneIfAvailable(bookId) == 0) {
            if (!books.existsById(bookId)) {
                throw new NotFoundException("Книга " + bookId + " не найдена");
            }
            throw new ConflictException("Все экземпляры книги уже выданы");
        }

        LocalDate today = LocalDate.now(clock);
        return loans.save(new Loan(null, bookId, borrower.strip(), today, today.plusDays(LOAN_DAYS), null));
    }

    public List<Loan> openLoans() {
        return loans.findByReturnedOnIsNullOrderByDueOnAscIdAsc();
    }

    @Transactional
    public void giveBack(long loanId) {
        Loan loan = loans.findById(loanId)
                .orElseThrow(() -> new NotFoundException("Выдача " + loanId + " не найдена"));

        if (loans.closeIfOpen(loanId, LocalDate.now(clock)) == 0) {
            throw new ConflictException("Эта книга уже возвращена");
        }
        books.putOneBack(loan.bookId());
    }
}
