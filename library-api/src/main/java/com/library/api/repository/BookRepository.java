package com.library.api.repository;

import com.library.api.entity.Book;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Integer> {

    /** Full-text search on title OR author (case-insensitive). */
    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%',:kw,'%')) " +
           "OR LOWER(b.author) LIKE LOWER(CONCAT('%',:kw,'%')) ORDER BY b.id")
    List<Book> search(@Param("kw") String keyword);

    /** Pessimistic write lock — used during issue to prevent race conditions. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Book b WHERE b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Integer id);

    /** Count total available copies across all books. */
    @Query("SELECT COALESCE(SUM(b.available), 0) FROM Book b")
    long sumAvailable();
}
