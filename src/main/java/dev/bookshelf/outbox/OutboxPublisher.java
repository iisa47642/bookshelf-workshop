package dev.bookshelf.outbox;

import org.springframework.stereotype.Service;

@Service
public class OutboxPublisher {

    private final OutboxRepository outbox;
    private final LoanEventSender sender;

    public OutboxPublisher(OutboxRepository outbox, LoanEventSender sender) {
        this.outbox = outbox;
        this.sender = sender;
    }

    public void publishBatch() {
        // TODO 5.2. Прочитай до 20 событий. Для каждого сначала sender.send,
        // затем outbox.markSent. При ошибке отправки отметка не ставится.
        throw new UnsupportedOperationException("TODO 5.2 · publishBatch");
    }
}
