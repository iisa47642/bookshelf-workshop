package dev.bookshelf.loan;

import dev.bookshelf.book.BookService;
import dev.bookshelf.outbox.OutboxRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class LoanService {

    private final LoanRepository loanRepository;

    private final BookService bookService;
    private final OutboxRepository outbox;

    public LoanService(LoanRepository loanRepository, BookService bookService, OutboxRepository outbox) {
        this.loanRepository = loanRepository;
        this.bookService = bookService;
        this.outbox = outbox;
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

    // TODO 4.4. Объедини закрытие выдачи, изменение остатка и outbox.append
    // в одной транзакции. Повторный возврат должен завершиться без изменений.
    public void giveBack(Long loanId) {
        loanRepository.giveBack(loanId, LocalDate.now());
        Long bookId = loanRepository.getBookId(loanId);
        bookService.increaseCopies(bookId);
    }
}
