package dev.bookshelf.loan;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDate;
import java.util.List;

public interface LoanRepository extends CrudRepository<Loan, Long> {
    @Query("SELECT * FROM loans WHERE returned_on IS NULL ORDER BY due_on, book_id ")
    List<Loan> findOpen();

    @Query("SELECT book_id FROM loans WHERE id = :loanId")
    Long getBookId(Long loanId);

    // TODO CRUD-1. Проверь, выдавали ли эту книгу хотя бы раз.
    // TODO CRUD-3. Добавь историю читателя и проверку наличия выдач по билету.

    // TODO CRUD-3. Закрой выдачу только один раз. Верни число изменённых строк.
    @Modifying
    @Query("UPDATE loans SET returned_on = :currentTime WHERE id = :loanId")
    void giveBack(Long loanId, LocalDate currentTime);

}
