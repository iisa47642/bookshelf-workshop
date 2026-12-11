package dev.bookshelf.notify.notification;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationFeed feed;

    public NotificationController(NotificationFeed feed) {
        this.feed = feed;
    }

    @GetMapping
    public List<NotificationView> forReader(@RequestParam String readerCode) {
        return feed.forReader(readerCode.strip());
    }
}
