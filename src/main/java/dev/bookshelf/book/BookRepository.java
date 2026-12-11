package dev.bookshelf.book;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends CrudRepository<Book, Long> {
    // TODO 2. Подключи Spring Data JDBC и добавь метод чтения по возрастанию id.
    List<Book> findAllByOrderByIdAsc();

    Book findBookById(Long id);

    @Modifying
    @Query("UPDATE books SET available_copies = available_copies-1 WHERE id = :id")
    void decreaseCopies(Long id);
    // TODO 4 и 5. Добавь SQL для выдачи и возврата одного экземпляра.

    @Modifying
    @Query("UPDATE books SET available_copies = available_copies+1 WHERE id = :id")
    void increaseCopies(Long id);
}
