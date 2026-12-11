package dev.bookshelf.jobs;

import dev.bookshelf.outbox.OutboxPublisher;
import org.jobrunr.jobs.annotations.Recurring;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("publisher")
public class OutboxPublishJob {

    private final OutboxPublisher publisher;

    public OutboxPublishJob(OutboxPublisher publisher) {
        this.publisher = publisher;
    }

    @Recurring(id = "publish-loan-events", interval = "PT1M")
    public void publishPending() {
        publisher.publishBatch();
    }
}
