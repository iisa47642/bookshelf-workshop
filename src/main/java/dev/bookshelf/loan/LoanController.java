package dev.bookshelf.loan;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @PostMapping("/books/{bookId}/loans")
    @ResponseStatus(HttpStatus.CREATED)
    public Loan borrow(@PathVariable long bookId, @Valid @RequestBody BorrowBookRequest request) {
        return service.borrow(bookId, request.borrower());
    }

    @GetMapping("/loans/open")
    public List<Loan> openLoans() {
        return service.openLoans();
    }

    @PostMapping("/loans/{loanId}/return")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void giveBack(@PathVariable long loanId) {
        service.giveBack(loanId);
    }
}
