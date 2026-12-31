package dev.bookshelf.book.service;

import dev.bookshelf.book.dto.ReaderRequest;
import dev.bookshelf.book.dto.ReaderView;
import dev.bookshelf.book.entity.Reader;
import dev.bookshelf.book.repository.ReaderRepository;
import dev.bookshelf.book.validator.ReaderLoanValidatorService;
import dev.bookshelf.book.validator.ReaderValidatorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReaderService {

    private final ReaderValidatorService readerValidatorService;
    private final ReaderLoanValidatorService readerLoanValidatorService;
    private final ReaderRepository readerRepository;

    public ReaderService(ReaderRepository readerRepository, ReaderValidatorService readerValidatorService, ReaderLoanValidatorService readerLoanValidatorService){
        this.readerRepository = readerRepository;
        this.readerValidatorService = readerValidatorService;
        this.readerLoanValidatorService = readerLoanValidatorService;
    }

    @Transactional
    public ReaderView create(String card_number, String name) {
        readerValidatorService.validate(null,name, card_number);
        Reader currrentReader = readerRepository.save(
                new Reader(null, card_number, name));
        return new ReaderView(currrentReader.getId(),
                currrentReader.getCard_number(), currrentReader.getName());
    }

    @Transactional(readOnly = true)
    public ReaderView get(Long id) {
        readerValidatorService.validate(id);
        return readerRepository.findReaderById(id);
    }

    @Transactional(readOnly = true)
    public List<ReaderView> list() {
        return readerRepository.getAllReaders();
    }

    @Transactional
    public ReaderView update(Long id, String name, String card_number) {
        readerValidatorService.validate(id, name, card_number);
        readerRepository.update(id, name, card_number);
        return readerRepository.findReaderById(id);
    }

    @Transactional
    public void delete(Long id) {
        // TODO CRUD-3. Учитывай историю выдач по билету.
        readerLoanValidatorService.validate(id);
        readerValidatorService.validate(id);
        readerRepository.deleteById(id);
    }
}
