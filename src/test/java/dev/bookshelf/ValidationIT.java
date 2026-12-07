package dev.bookshelf;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ValidationIT extends ShelfTestSupport {

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"title\":\"   \",\"copies\":1}",
            "{\"title\":\"Дюна\",\"copies\":0}",
            "{\"title\":\"Дюна\"}",
            "{\"copies\":1}"
    })
    void invalidRequestReturns400(String json) throws Exception {
        mvc.perform(post("/api/books").contentType(APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void unknownBookReturns404WithExplanation() throws Exception {
        mvc.perform(get("/api/books/-1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Книга -1 не найдена"));
    }
}
