package dev.bookshelf.book.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;

@Table(name = "loans")
public class Loan{
    @Id
    private Long id;
    private Long readerId;
    private Long bookId;
    // TODO CRUD-3. Добавь поле readerId, параметр конструктора и геттер для него.
    @Column(value = "borrower_name")
    private String borrower;
    private LocalDate borrowedOn;
    private LocalDate dueOn;
    private LocalDate returnedOn;

    public Loan(Long id, Long readerId, Long bookId, String borrower, LocalDate borrowedOn, LocalDate dueOn, LocalDate returnedOn) {
        this.id = id;
        this.readerId = readerId;
        this.bookId = bookId;
        this.borrower = borrower;
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
        this.returnedOn = returnedOn;
    }

    public Long getId() {
        return id;
    }

    public Long getReaderId(){return readerId;}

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
