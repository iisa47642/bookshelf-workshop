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

    // TODO 4.3. Обновляй только открытую выдачу. Верни число изменённых строк.
    @Modifying
    @Query("UPDATE loans SET returned_on = :currentTime WHERE id = :loanId")
    void giveBack(Long loanId, LocalDate currentTime);

}
