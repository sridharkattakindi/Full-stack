package com.producer.repository;

import com.producer.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByIsFavouriteTrue();

    boolean existsByIsbn(String isbn);
}


