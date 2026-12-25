package dev.bookshelf.book.service;

import dev.bookshelf.book.dto.ReaderRequest;
import dev.bookshelf.book.dto.ReaderView;
import dev.bookshelf.book.entity.Reader;
import dev.bookshelf.book.repository.ReaderRepository;
import dev.bookshelf.book.validator.ReaderValidatorService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReaderService {

    private final ReaderValidatorService readerValidatorService;
    private final ReaderRepository readerRepository;

    public ReaderService(ReaderRepository readerRepository, ReaderValidatorService readerValidatorService){
        this.readerRepository = readerRepository;
        this.readerValidatorService = readerValidatorService;
    }

    public ReaderView create(String card_number, String name) {
        readerValidatorService.validate(null,name, card_number);
        Reader currrentReader = readerRepository.save(
                new Reader(null, card_number, name));
        return new ReaderView(currrentReader.getId(),
                currrentReader.getCard_number(), currrentReader.getName());
    }

    public ReaderView get(Long id) {
        readerValidatorService.validate(id);
        return readerRepository.findReaderById(id);
    }

    public List<ReaderView> list() {
        return readerRepository.getAllReaders();
    }

    public ReaderView update(Long id, String name, String card_number) {
        readerValidatorService.validate(id, name, card_number);
        readerRepository.update(id, name, card_number);
        return readerRepository.findReaderById(id);
    }

    public void delete(Long id) {
        // TODO CRUD-3. Учитывай историю выдач по билету.
        readerValidatorService.validate(id);
        readerRepository.deleteById(id);
    }
}
