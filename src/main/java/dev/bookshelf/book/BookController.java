package dev.bookshelf.book;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @GetMapping
    public List<Book> list() {
        return List.of();
    }

    public Book add(AddBookRequest request) {
        throw new UnsupportedOperationException("TODO 2");
    }

    public Book get(long id) {
        throw new UnsupportedOperationException("TODO 2");
    }
}
