package dev.bookshelf.notify.messaging;

import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class LoanEventDecoder {

    private final ObjectMapper json;

    public LoanEventDecoder(ObjectMapper json) {
        this.json = json;
    }

    public LoanEvent decode(String key, String value) {
        if (value == null) {
            throw new InvalidLoanEventException("У записи отсутствует значение");
        }
        LoanEvent event;
        try {
            event = json.readValue(value, LoanEvent.class);
        } catch (JacksonException error) {
            throw new InvalidLoanEventException("Неверный формат JSON события", error);
        }
        if (event == null || event.eventId() == null || event.occurredAt() == null
                || event.loanId() <= 0 || event.bookId() <= 0) {
            throw new InvalidLoanEventException("Нужны UUID события, момент, номера выдачи и книги");
        }
        if (!Long.toString(event.loanId()).equals(key)) {
            throw new InvalidLoanEventException("Ключ записи должен совпадать с номером выдачи");
        }
        if (!"LoanReturned".equals(event.type()) && !"LoanBorrowed".equals(event.type())) {
            throw new InvalidLoanEventException("Неизвестный тип события");
        }
        return event;
    }
}
