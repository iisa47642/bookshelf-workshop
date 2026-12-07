package dev.bookshelf;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReturnIT extends ShelfTestSupport {

    @Test
    void returningACopyClosesTheLoanAndPutsOneCopyBack() throws Exception {
        long bookId = insertBook("Незнайка на Луне", 2);
        long loanId = responseId(borrow(bookId).andExpect(status().isCreated()).andReturn());

        giveBack(loanId).andExpect(status().isNoContent()).andExpect(content().string(""));
        assertThat(availableCopies(bookId)).isEqualTo(2);
        assertThat(db.sql("SELECT returned_on FROM loans WHERE id = ?").param(loanId)
                .query(LocalDate.class).single()).isEqualTo(LocalDate.of(2026, 3, 1));
        mvc.perform(get("/api/loans/open")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", not(hasItem((int) loanId))));

        giveBack(loanId).andExpect(status().isConflict());
        assertThat(availableCopies(bookId)).isEqualTo(2);
        assertThat(loanCount(bookId)).isEqualTo(1);
    }

    @Test
    void unknownLoanReturns404() throws Exception {
        giveBack(-1).andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }
}
