package dev.bookshelf.book.controller;

import dev.bookshelf.book.dto.BorrowBookRequest;
import dev.bookshelf.book.entity.Loan;
import dev.bookshelf.book.service.LoanService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService){
        this.loanService = loanService;
    }

    // TODO CRUD-3. Научи этот же адрес принимать выдачу по билету.
    @PostMapping()
    public Loan borrow(@RequestBody BorrowBookRequest request) {
        return loanService.borrow(request.bookId(), request.borrower());
    }

    @GetMapping("/open")
    public List<Loan> openLoans() {
        return loanService.openLoans();
    }

    public List<Loan> byReader(long readerId) {
        throw new UnsupportedOperationException("TODO CRUD-3 · byReader");
    }

    @PostMapping("/{loanId}/return")
    public void giveBack(@PathVariable Long loanId) {
        loanService.giveBack(loanId);
    }
}
