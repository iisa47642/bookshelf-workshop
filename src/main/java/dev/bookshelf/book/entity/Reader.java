package dev.bookshelf.book.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table(name = "readers")
public class Reader {
    @Id
    private Long id;
    private String card_number;
    private String name;

    public Reader(Long id, String card_number, String name){
        this.id = id;
        this.card_number = card_number;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getCard_number() {
        return card_number;
    }

    public String getName() {
        return name;
    }

    // TODO CRUD-2. Опиши читателя из таблицы readers, его номер билета и имя.
}
