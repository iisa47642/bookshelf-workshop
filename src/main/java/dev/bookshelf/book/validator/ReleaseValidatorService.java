package dev.bookshelf.book.validator;

import dev.bookshelf.book.entity.Loan;
import dev.bookshelf.book.exception.LoanNotFoundException;
import dev.bookshelf.book.repository.LoanRepository;
import org.springframework.stereotype.Service;

@Service
public class ReleaseValidatorService {

    private final LoanRepository loanRepository;

    public ReleaseValidatorService(LoanRepository loanRepository) {
        this.loanRepository = loanRepository;
    }

    public void validate(Long loanId){
        if (isLoanClosed(loanId)){
            throw new IllegalArgumentException("Данная выдача уже закрыта");
        };
    }

    private boolean isLoanClosed(Long loanId){
        Loan currentLoan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Заявка с таким id не найдена"));
        return currentLoan.getReturnedOn() != null;
    }
}
