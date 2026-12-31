package dev.bookshelf.book.dto;

import jakarta.validation.constraints.NotNull;

// TODO CRUD-1. Проверь новое название.
public record RenameBookRequest(@NotNull(message = "Имя не может быть null") String title) {
}
