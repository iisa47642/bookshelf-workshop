package dev.bookshelf.notify.subscription;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService service;

    public SubscriptionController(SubscriptionService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionView subscribe(@Valid @RequestBody CreateSubscriptionRequest request) {
        return service.subscribe(request.readerCode(), request.bookId()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.CONFLICT, "Активная подписка уже есть"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable long id) {
        switch (service.cancel(id)) {
            case DONE -> { }
            case ALREADY_NOTIFIED -> throw new ResponseStatusException(HttpStatus.CONFLICT, "Уведомление уже создано");
            case NOT_FOUND -> throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Подписка не найдена");
        }
    }
}
