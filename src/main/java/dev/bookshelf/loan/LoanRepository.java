package dev.bookshelf.loan;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDate;
import java.util.List;

public interface LoanRepository extends CrudRepository<Loan, Long> {

    List<Loan> findByReturnedOnIsNullOrderByDueOnAscIdAsc();

    @Modifying
    @Query("""
            UPDATE loans
               SET returned_on = :today
             WHERE id = :loanId AND returned_on IS NULL
            """)
    int closeIfOpen(long loanId, LocalDate today);
}
