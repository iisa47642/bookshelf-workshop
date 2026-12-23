package dev.bookshelf;

import dev.bookshelf.book.service.LoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoanTransactionIT extends ShelfTestSupport {

    @Test
    void stockIsRestoredWhenPostgresRejectsTheLoan(@Autowired LoanService loans) {
        long bookId = insertBook("Книга для проверки отката", 1);

        // Прямой вызов Spring-бина обходит MVC. Вторая запись нарушит varchar(80).
        var tooLongForColumn = "я".repeat(81);
        assertThatThrownBy(() -> loans.borrow(bookId, tooLongForColumn))
                .rootCause().isInstanceOfSatisfying(SQLException.class,
                        error -> assertThat(error.getSQLState()).isEqualTo("22001"));

        assertThat(availableCopies(bookId)).isEqualTo(1);
        assertThat(loanCount(bookId)).isZero();
    }
}
