package dev.bookshelf.notify.notification;

import dev.bookshelf.notify.messaging.LoanEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReturnNotificationService {

    private final ProcessedEventRepository events;
    private final NotificationRepository notifications;

    public ReturnNotificationService(ProcessedEventRepository events, NotificationRepository notifications) {
        this.events = events;
        this.notifications = notifications;
    }

    @Transactional
    public void apply(LoanEvent event) {
        // TODO 3.5. Зарегистрируй UUID. Уведоми подписчиков только для нового UUID.
        throw new UnsupportedOperationException("TODO 3.5 · apply");
    }
}
