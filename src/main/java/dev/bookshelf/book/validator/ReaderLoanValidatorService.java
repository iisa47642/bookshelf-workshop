package dev.bookshelf.book.validator;

import dev.bookshelf.book.repository.LoanRepository;
import org.springframework.stereotype.Service;

@Service
public class ReaderLoanValidatorService {

    private final LoanRepository loanRepository;

    public ReaderLoanValidatorService(LoanRepository loanRepository) {
        this.loanRepository = loanRepository;
    }

    public void validate(Long readerId){
        if (isLoansExistsByReaderId(readerId)){
            throw new IllegalArgumentException("Невозможно удалить читателя с историей заявок");
        }
    }

    private boolean isLoansExistsByReaderId(Long readerId){
        return !loanRepository.findLoansById(readerId).isEmpty();
    }
}
