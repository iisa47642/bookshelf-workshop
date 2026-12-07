package dev.bookshelf;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@Import(ShelfTestSupport.TestSetup.class)
abstract class ShelfTestSupport {

    @TestConfiguration(proxyBeanMethods = false)
    static class TestSetup {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:16-alpine");
        }

        @Bean
        @Primary
        Clock testClock() {
            return Clock.fixed(Instant.parse("2026-03-01T10:00:00Z"), ZoneOffset.UTC);
        }
    }

    @Autowired MockMvc mvc;
    @Autowired JdbcClient db;

    long insertBook(String title, int copies) {
        return db.sql("INSERT INTO books (title, available_copies) VALUES (?, ?) RETURNING id")
                .param(title).param(copies).query(Long.class).single();
    }

    int availableCopies(long bookId) {
        return db.sql("SELECT available_copies FROM books WHERE id = ?")
                .param(bookId).query(Integer.class).single();
    }

    int loanCount(long bookId) {
        return db.sql("SELECT count(*) FROM loans WHERE book_id = ?")
                .param(bookId).query(Integer.class).single();
    }

    ResultActions borrow(long bookId) throws Exception {
        return mvc.perform(post("/api/books/{id}/loans", bookId)
                .contentType(APPLICATION_JSON).content("""
                        {"borrower":"Аня"}
                        """));
    }

    ResultActions giveBack(long loanId) throws Exception {
        return mvc.perform(post("/api/loans/{id}/return", loanId));
    }

    static long responseId(MvcResult result) throws Exception {
        String body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return JsonPath.<Number>read(body, "$.id").longValue();
    }
}
