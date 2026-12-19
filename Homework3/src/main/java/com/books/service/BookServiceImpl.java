package com.books.service;

import com.books.exception.BookNotFoundException;
import com.books.exception.InvalidBookException;
import com.books.model.Book;
import com.books.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    public Book createBook(Book book) {
        if (book == null) {
            throw new InvalidBookException("Book data must not be null.");
        }
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new InvalidBookException("Book title must not be empty.");
        }
        if (book.getAuthor() == null || book.getAuthor().isBlank()) {
            throw new InvalidBookException("Book author must not be empty.");
        }

        book.setTitle(book.getTitle().trim());
        book.setAuthor(book.getAuthor().trim());

        return bookRepository.save(book);
    }

    @Override
    public void deleteBook(Long id) {
        if (id == null) {
            throw new InvalidBookException("Book ID must not be null.");
        }

        if (bookRepository.findById(id).isEmpty()) {
            throw new BookNotFoundException("Book with ID " + id + " not found.");
        }

        bookRepository.deleteById(id);
    }
}