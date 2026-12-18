package com.books.repository;

import com.books.model.Book;
import java.util.List;
import java.util.Optional;

public interface BookRepository {
    List<Book> findAll();
    Book save(Book book);
    Optional<Book> findById(Long id);
    boolean deleteById(Long id);
}