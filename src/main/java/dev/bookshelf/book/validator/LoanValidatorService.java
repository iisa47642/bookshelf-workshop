package dev.bookshelf.book.validator;

import dev.bookshelf.book.entity.Book;
import dev.bookshelf.book.repository.BookRepository;
import dev.bookshelf.book.repository.LoanRepository;
import org.springframework.stereotype.Service;

@Service
public class LoanValidatorService {

    public void validate(Long readerId, String borrower){
        if (!isOnlyParameter(readerId, borrower)){
            throw new IllegalArgumentException("Недопустимое количество параметров");
        }
    }


    private boolean isOnlyParameter(Long readerId, String borrower){
        int numberOfGivenParameters = 0;
        if (readerId != null) numberOfGivenParameters++;
        if (borrower != null) numberOfGivenParameters++;
        return numberOfGivenParameters == 1;
    }
}
