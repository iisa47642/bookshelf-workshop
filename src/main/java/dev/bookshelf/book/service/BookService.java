package dev.bookshelf.book.service;

import dev.bookshelf.book.entity.Book;
import dev.bookshelf.book.dto.BookRecommendation;
import dev.bookshelf.book.validator.BookValidatorService;
import dev.bookshelf.book.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService{

    private final BookRepository bookRepository;
    private final BookValidatorService bookValidatorService;
    private final BookLoanService bookLoanService;

    public BookService(BookRepository bookRepository, BookValidatorService bookValidatorService, BookLoanService bookLoanService){
        this.bookRepository = bookRepository;
        this.bookValidatorService = bookValidatorService;
        this.bookLoanService = bookLoanService;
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
    public Book get(Long id) {
        return bookRepository.findBookById(id);
    }

    @Transactional
    public Book rename(Long id, String title) {
        bookValidatorService.validate(id, title);
        bookRepository.rename(id, title);
        return bookRepository.findBookById(id);
    }

    @Transactional
    public void delete(Long id) {
        if (bookLoanService.isLoanExists(id)) {
            throw new IllegalArgumentException("Невозможно удалить книгу с историей выдач");
        }
        bookRepository.deleteById(id);
    }

    public List<BookRecommendation> recommendations() {
        throw new UnsupportedOperationException("TODO CRUD-5 · recommendations");
    }

    // TODO CRUD-3. Проверь, удалось ли занять свободный экземпляр.
    public int decreaseCopies(Long id){
        return bookRepository.decreaseCopies(id);
    }

    public void increaseCopies(Long id){
        bookRepository.increaseCopies(id);
    }
}
