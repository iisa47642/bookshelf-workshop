package dev.bookshelf.book.controller;

import dev.bookshelf.book.dto.ReaderRequest;
import dev.bookshelf.book.dto.ReaderView;
import dev.bookshelf.book.service.ReaderService;
import org.springframework.web.bind.annotation.*;

import java.io.Reader;
import java.util.List;

@RestController
@RequestMapping("/api/readers")
public class ReaderController {

    private final ReaderService readerService;

    public ReaderController(ReaderService readerService) {
        this.readerService = readerService;
    }

    @PostMapping()
    public ReaderView create(@RequestBody ReaderRequest request) {
        return readerService.create(request.cardNumber(), request.name());
    }

    @GetMapping("/{id}")
    public ReaderView get(@PathVariable Long id) {
        return readerService.get(id);
    }

    @GetMapping()
    public List<ReaderView> list() {
        return readerService.list();
    }

    @PutMapping("/{id}")
    public ReaderView update(@PathVariable Long id, @RequestBody ReaderRequest request) {
        return readerService.update(id, request.name(), request.cardNumber());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        readerService.delete(id);
    }
}
