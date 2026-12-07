package dev.bookshelf.book;

// TODO 2. Свяжи запись с таблицей books и укажи первичный ключ.
public record Book(Long id, String title, int availableCopies) {
}
