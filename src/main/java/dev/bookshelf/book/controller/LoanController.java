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
    @PostMapping("/borrow")
    public Loan borrow(@RequestBody BorrowBookRequest request) {
        return loanService.borrow(request.bookId(), null, request.borrower());
    }

    @PostMapping("/borrowByReader")
    public Loan borrowByReaderId(@RequestBody BorrowBookRequest request) {
        return loanService.borrow(request.bookId(), request.readerId(), null);
    }

    @GetMapping("/open")
    public List<Loan> openLoans() {
        return loanService.openLoans();
    }

    @GetMapping("/{readerId}")
    public List<Loan> byReader(@PathVariable Long readerId) {
        return loanService.byReader(readerId);
    }

    @PostMapping("/{loanId}/return")
    public void giveBack(@PathVariable Long loanId) {
        loanService.giveBack(loanId);
    }
}
