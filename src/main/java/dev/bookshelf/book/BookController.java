package dev.bookshelf.book;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService){
        this.bookService = bookService;
    }

    @GetMapping()
    public List<Book> list() {
        return bookService.list();
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public Book add(@RequestBody AddBookRequest request) {
        return bookService.add(request.title(), request.copies());
    }

    @GetMapping("/{id}")
    public Book get(@PathVariable long id) {
        return bookService.get(id);
    }
}
