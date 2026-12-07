package dev.bookshelf.book;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface BookRepository extends CrudRepository<Book, Long> {

    List<Book> findAllByOrderByIdAsc();

    @Modifying
    @Query("""
            UPDATE books
               SET available_copies = available_copies - 1
             WHERE id = :bookId AND available_copies > 0
            """)
    int takeOneIfAvailable(long bookId);

    @Modifying
    @Query("UPDATE books SET available_copies = available_copies + 1 WHERE id = :bookId")
    void putOneBack(long bookId);
}
