package dev.bookshelf.book;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService{

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository){
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<Book> list() {
        return bookRepository.findAllByOrderByIdAsc();
    }

    @Transactional
    public Book add(String title, int copies) {
        return bookRepository.save(new Book(null, title, copies));
    }

    @Transactional(readOnly = true)
    public Book get(long id) {
        return bookRepository.findBookById(id);
    }

    public void decreaseCopies(Long id){
        bookRepository.decreaseCopies(id);
    }

    public void increaseCopies(Long id){
        bookRepository.increaseCopies(id);
    }
}
