package dev.bookshelf.book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AddBookRequest(
        @NotBlank @Size(max = 160) String title,
        @NotNull @Positive Integer copies
) {
}
