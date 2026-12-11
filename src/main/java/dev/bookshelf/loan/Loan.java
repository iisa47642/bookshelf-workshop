package dev.bookshelf.loan;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;

// TODO 4. Свяжи запись с таблицей loans.
@Table(name = "loans")
public class Loan{
    @Id
    private Long id;
    private Long bookId;
    @Column(value = "borrower_name")
    private String borrower;
    private LocalDate borrowedOn;
    private LocalDate dueOn;
    private LocalDate returnedOn;

    public Loan(Long id, Long bookId, String borrower, LocalDate borrowedOn, LocalDate dueOn, LocalDate returnedOn) {
        this.id = id;
        this.bookId = bookId;
        this.borrower = borrower;
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
        this.returnedOn = returnedOn;
    }

    public Long getId() {
        return id;
    }

    public Long getBookId() {
        return bookId;
    }

    public String getBorrower() {
        return borrower;
    }

    public LocalDate getBorrowedOn() {
        return borrowedOn;
    }

    public LocalDate getDueOn() {
        return dueOn;
    }

    public LocalDate getReturnedOn() {
        return returnedOn;
    }
}
