package dev.bookshelf.book.repository;

import dev.bookshelf.book.entity.Book;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends CrudRepository<Book, Long> {
    List<Book> findAllByOrderByIdAsc();

    // TODO CRUD-1. Предусмотри отсутствие книги и безопасное изменение названия.
    Book findBookById(Long id);

    // TODO CRUD-3. Уменьшай только положительный остаток и верни число изменённых строк.
    @Modifying
    @Query("UPDATE books SET available_copies = available_copies-1 WHERE id = :id AND available_copies >= 1")
    int decreaseCopies(Long id);

    @Modifying
    @Query("UPDATE books SET available_copies = available_copies+1 WHERE id = :id")
    void increaseCopies(Long id);

    @Modifying
    @Query("UPDATE books SET title = :title WHERE id = :id")
    void rename(Long id, String title);

    // TODO CRUD-5. Добавь один запрос для списка рекомендаций.
}
