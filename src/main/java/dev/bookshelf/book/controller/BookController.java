package dev.bookshelf.book.controller;

import dev.bookshelf.book.entity.Book;
import dev.bookshelf.book.dto.BookRecommendation;
import dev.bookshelf.book.dto.RenameBookRequest;
import dev.bookshelf.book.dto.AddBookRequest;
import dev.bookshelf.book.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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
    public Book get(@PathVariable Long id) {
        return bookService.get(id);
    }

    @PatchMapping("/{id}")
    public Book rename(@PathVariable Long id, @Valid @RequestBody RenameBookRequest request) {
        return bookService.rename(id, request.title());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void delete(@PathVariable Long id) {
        bookService.delete(id);
    }

    public List<BookRecommendation> recommendations() {
        throw new UnsupportedOperationException("TODO CRUD-5 · recommendations");
    }
}
