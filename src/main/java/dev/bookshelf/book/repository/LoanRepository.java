package dev.bookshelf.book.repository;

import dev.bookshelf.book.entity.Loan;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDate;
import java.util.List;

public interface LoanRepository extends CrudRepository<Loan, Long> {
    @Query("SELECT * FROM loans WHERE returned_on IS NULL ORDER BY due_on, book_id ")
    List<Loan> findOpen();

    @Query("SELECT * FROM loans WHERE book_id = :bookId")
    List<Loan> findByBookId(Long bookId);

    @Query("SELECT book_id FROM loans WHERE id = :loanId")
    Long getBookId(Long loanId);

    @Query("SELECT * FROM loans WHERE reader_id = :readerId ORDER BY borrowed_on DESC")
    List<Loan> findLoansById(Long readerId);
    // TODO CRUD-3. Добавь историю читателя и проверку наличия выдач по билету.

    @Query("SELECT * FROM loans WHERE id = :loanId FOR UPDATE ")
    Loan lockForUpdate(Long loanId);

    // TODO CRUD-3. Закрой выдачу только один раз. Верни число изменённых строк.
    @Modifying
    @Query("UPDATE loans SET returned_on = :currentTime WHERE id = :loanId")
    void giveBack(Long loanId, LocalDate currentTime);

}
