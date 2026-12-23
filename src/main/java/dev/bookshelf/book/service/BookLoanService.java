package dev.bookshelf.book.service;

import dev.bookshelf.book.entity.Loan;
import dev.bookshelf.book.repository.BookRepository;
import dev.bookshelf.book.repository.LoanRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookLoanService {

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    public BookLoanService(BookRepository bookRepository, LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }


    public boolean isLoanExists(Long bookId){
        return (!loanRepository.findByBookId(bookId).isEmpty());
    }
}
