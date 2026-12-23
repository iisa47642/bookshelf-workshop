package dev.bookshelf.book.validator;

import dev.bookshelf.book.errors.BookNotFoundException;
import dev.bookshelf.book.repository.BookRepository;
import org.springframework.stereotype.Service;

@Service
public class BookValidatorService {

    private final BookRepository bookRepository;

    public BookValidatorService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public void validate(Long id, String title){
        if (!isTitleValid(title)){
            throw new IllegalArgumentException("Некорректное название книги");
        }
        if (!isBookExists(id)){
            throw new BookNotFoundException("Книга с таким id не найдена");
        }
    }

    private boolean isTitleValid(String title){
        return title != null && !(title.isBlank()) && title.length() < 160;
    }

    private boolean isBookExists(Long id){
        return bookRepository.findById(id).isPresent();
    }
}
