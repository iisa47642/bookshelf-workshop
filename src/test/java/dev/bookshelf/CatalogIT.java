package dev.bookshelf;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CatalogIT extends ShelfTestSupport {

    @Test
    void bookIsSavedAndCanBeReadById() throws Exception {
        var created = mvc.perform(post("/api/books").contentType(APPLICATION_JSON).content("""
                        {"title":"  Хоббит  ","copies":2}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Хоббит"))
                .andExpect(jsonPath("$.availableCopies").value(2))
                .andReturn();
        long id = responseId(created);

        assertThat(availableCopies(id)).isEqualTo(2);
        mvc.perform(get("/api/books/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Хоббит"))
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void catalogReadsExistingRowsInIdOrder() throws Exception {
        long first = insertBook("Первая книга", 1);
        long second = insertBook("Вторая книга", 3);
        var result = mvc.perform(get("/api/books")).andExpect(status().isOk()).andReturn();

        String body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        List<Number> ids = JsonPath.read(body, "$[*].id");
        assertThat(ids.stream().map(Number::longValue).toList()).isSorted().containsSubsequence(first, second);
    }
}
