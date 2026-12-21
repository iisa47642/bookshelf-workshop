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

    public Book rename(long id, String title) {
        throw new UnsupportedOperationException("TODO CRUD-1 · rename");
    }

    public void delete(long id) {
        throw new UnsupportedOperationException("TODO CRUD-1 · delete");
    }

    public List<BookRecommendation> recommendations() {
        throw new UnsupportedOperationException("TODO CRUD-5 · recommendations");
    }

    // TODO CRUD-3. Проверь, удалось ли занять свободный экземпляр.
    public void decreaseCopies(Long id){
        bookRepository.decreaseCopies(id);
    }

    public void increaseCopies(Long id){
        bookRepository.increaseCopies(id);
    }
}
