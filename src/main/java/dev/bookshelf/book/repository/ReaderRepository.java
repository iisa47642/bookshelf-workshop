package dev.bookshelf.book.repository;

import dev.bookshelf.book.dto.ReaderView;
import dev.bookshelf.book.entity.Reader;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReaderRepository extends CrudRepository <Reader, Long> {
    // TODO CRUD-2. Подключи Spring Data JDBC. Продумай поиск по номеру билета
    // и порядок выдачи списка читателей.

    @Query("SELECT EXISTS (SELECT 1  FROM readers WHERE card_number = :card_number)")
    boolean findByCardNumber(String card_number);

    @Query("SELECT EXISTS (SELECT 1  FROM readers WHERE card_number = :card_number AND id <> :id)")
    boolean findByCardNumberAndIdNot(Long id, String card_number);

    @Query("SELECT * FROM readers ORDER BY id")
    List<ReaderView> getAllReaders();

    @Query("SELECT * FROM readers WHERE id = :id")
    ReaderView findReaderById(Long id);

    @Modifying
    @Query("UPDATE readers SET card_number = :card_number, name = :name WHERE id = :id")
    void update(Long id, String name, String card_number);
}
