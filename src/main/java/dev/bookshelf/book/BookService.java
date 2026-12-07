package dev.bookshelf.book;

import dev.bookshelf.error.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository books;

    public BookService(BookRepository books) {
        this.books = books;
    }

    public List<Book> list() {
        return books.findAllByOrderByIdAsc();
    }

    public Book add(String title, int copies) {
        return books.save(new Book(null, title.strip(), copies));
    }

    public Book get(long id) {
        return books.findById(id)
                .orElseThrow(() -> new NotFoundException("Книга " + id + " не найдена"));
    }
}
