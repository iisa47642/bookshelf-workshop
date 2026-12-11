package dev.bookshelf.notify.subscription;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateSubscriptionRequest(
        @NotBlank @Size(max = 64) String readerCode,
        @NotNull @Positive Long bookId
) {
}
