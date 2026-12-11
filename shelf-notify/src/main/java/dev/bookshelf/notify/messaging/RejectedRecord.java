package dev.bookshelf.notify.messaging;

public record RejectedRecord(String sourceTopic, int sourcePartition, long sourceOffset,
                             String key, String value, String reason) {
}
