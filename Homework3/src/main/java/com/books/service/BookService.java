package com.books.service;

import com.books.model.Book;
import java.util.List;

public interface BookService {
    List<Book> getAllBooks();
    Book createBook(Book book);
    void deleteBook(Long id);
}