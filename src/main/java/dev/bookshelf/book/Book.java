package dev.bookshelf.book;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

// TODO 2. Свяжи запись с таблицей books и укажи первичный ключ.
@Table(name = "books")
public class Book {
    @Id
    private Long id;
    private String title;
    private Integer availableCopies;

    public Book(Long id, String title, Integer availableCopies) {
        this.id = id;
        this.title = title;
        this.availableCopies = availableCopies;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Integer getAvailableCopies() {
        return availableCopies;
    }
}

