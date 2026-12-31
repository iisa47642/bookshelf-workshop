package dev.bookshelf.book.validator;

import dev.bookshelf.book.exception.CardNumberAlreadyExistsException;
import dev.bookshelf.book.exception.ReaderNotFoundException;
import dev.bookshelf.book.repository.ReaderRepository;
import org.springframework.stereotype.Service;

@Service
public class ReaderValidatorService {

    private final ReaderRepository readerRepository;

    public ReaderValidatorService(ReaderRepository readerRepository) {
        this.readerRepository = readerRepository;
    }

//    public void validate(String name, String card_number){
//        if (!isNameValid(name)){
//            throw new IllegalArgumentException("Некорректное имя");
//        }
//        if (!isCardNumberValid(card_number)){
//            throw new IllegalArgumentException("Некорректный номер читательского билета");
//        }
//        if (!isCardNumberUnique(card_number)){
//            throw new CardNumberAlreadyExistsException("Номер читательского билета уже занят");
//        }
//    }

    public void validate(Long id){
        if (id != null && !isReaderExists(id)){
            throw new ReaderNotFoundException("Пользователя с таким id не существует");
        }
    }

    public void validate(Long id, String name, String card_number){
        if (id != null && !isReaderExists(id)){
            throw new ReaderNotFoundException("Пользователя с таким id не существует");
        }
        if (!isNameValid(name)){
            throw new IllegalArgumentException("Некорректное имя");
        }
        if (!isCardNumberValid(card_number)){
            throw new IllegalArgumentException("Некорректный номер читательского билета");
        }
        if (id != null && !isCardNumberUnique(id, card_number)){
            throw new CardNumberAlreadyExistsException("Номер читательского билета уже занят");
        }
    }

    private boolean isNameValid(String name){
        return name != null && !(name.isBlank()) && name.length() <= 80;
    }

    private boolean isCardNumberValid(String card_number){
        return card_number != null && (!card_number.isBlank()) && card_number.length()==6;
    }

    private boolean isCardNumberUnique(String card_number){
        return !readerRepository.findByCardNumber(card_number);
    }

    private boolean isCardNumberUnique(Long id, String card_number){
        return !readerRepository.findByCardNumberAndIdNot(id, card_number);
    }

    private boolean isReaderExists(Long id){
        return readerRepository.existsById(id);
    }

}
