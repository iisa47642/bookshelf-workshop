package dev.bookshelf;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LoanIT extends ShelfTestSupport {

    @Test
    void friendBorrowsACopyForTwoWeeks() throws Exception {
        long bookId = insertBook("Пикник на обочине", 2);
        var result = borrow(bookId)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.borrower").value("Аня"))
                .andExpect(jsonPath("$.bookId").value(bookId))
                .andExpect(jsonPath("$.borrowedOn").value("2026-03-01"))
                .andExpect(jsonPath("$.dueOn").value("2026-03-15"))
                .andExpect(jsonPath("$.returnedOn").isEmpty())
                .andReturn();

        assertThat(availableCopies(bookId)).isEqualTo(1);
        assertThat(loanCount(bookId)).isEqualTo(1);
        mvc.perform(get("/api/loans/open"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) responseId(result))));
    }

    @Test
    void lastCopyCannotBeBorrowedTwice() throws Exception {
        long bookId = insertBook("Дюна", 1);
        borrow(bookId).andExpect(status().isCreated());
        borrow(bookId).andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
        assertThat(availableCopies(bookId)).isZero();
        assertThat(loanCount(bookId)).isEqualTo(1);
    }

    @Test
    void missingBookCannotBeBorrowed() throws Exception {
        borrow(-1).andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void blankNameIsRejectedBeforeStockChanges() throws Exception {
        long bookId = insertBook("Остров сокровищ", 1);
        mvc.perform(post("/api/books/{id}/loans", bookId)
                        .contentType(APPLICATION_JSON).content("""
                                {"borrower":" "}
                                """))
                .andExpect(status().isBadRequest());

        assertThat(availableCopies(bookId)).isEqualTo(1);
        assertThat(loanCount(bookId)).isZero();
    }
}
