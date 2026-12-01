package com.producer.service;

import com.producer.dto.CreateBookRequest;
import com.producer.model.Book;
import com.producer.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> findAll() {
        return repository.findAll();
    }

    public Book findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    @Transactional
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public Book setActive(Long id, boolean active) {
        Book book = repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        book.setActive(active);
        return repository.save(book);
    }

    // Return only favourite books
    public List<Book> findFavourites() {
        return repository.findByIsFavouriteTrue();
    }

    @Transactional
    public Book setFavourite(Long id, boolean favourite) {
        Book book = repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        book.setIsFavourite(favourite);
        return repository.save(book);
    }

    @Transactional
    public Book create(CreateBookRequest request) {
        Book book = Book.builder()
                .title(request.title())
                .description(request.description())
                .author(request.author())
                .price(request.price())
                .isbn(generateUniqueIsbn())
                .publishedDate(LocalDate.now())
                .active(true)
                .isFavourite(false)
                .imageUrl(resolveImageUrl(request.imageUrl(), request.title(), request.author()))
                .build();

        return repository.save(book);
    }

    @Transactional
    public Book update(Long id, Book bookDetails) {
        Book book = repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        if (bookDetails.getTitle() != null) {
            book.setTitle(bookDetails.getTitle());
        }
        if (bookDetails.getAuthor() != null) {
            book.setAuthor(bookDetails.getAuthor());
        }
        if (bookDetails.getIsbn() != null) {
            book.setIsbn(bookDetails.getIsbn());
        }
        if (bookDetails.getDescription() != null) {
            book.setDescription(bookDetails.getDescription());
        }
        if (bookDetails.getPrice() != null) {
            book.setPrice(bookDetails.getPrice());
        }
        if (bookDetails.getPublishedDate() != null) {
            book.setPublishedDate(bookDetails.getPublishedDate());
        }
        if (bookDetails.getActive() != null) {
            book.setActive(bookDetails.getActive());
        }
        if (bookDetails.getImageUrl() != null) {
            book.setImageUrl(bookDetails.getImageUrl());
        }
        return repository.save(book);
    }

    private String generateUniqueIsbn() {
        String isbn;
        do {
            isbn = "AUTO-" + UUID.randomUUID().toString().replace("-", "").substring(0, 13).toUpperCase(Locale.ROOT);
        } while (repository.existsByIsbn(isbn));
        return isbn;
    }

    private String resolveImageUrl(String requestedImageUrl, String title, String author) {
        if (requestedImageUrl != null && !requestedImageUrl.isBlank()) {
            return requestedImageUrl.trim();
        }
        return generateImageUrl(title, author);
    }

    private String generateImageUrl(String title, String author) {
        String titlePart = sanitizeForUrl(title);
        String authorPart = sanitizeForUrl(author);
        return "https://dummyimage.com/600x900/1f2937/ffffff&text=" + titlePart + "+by+" + authorPart;
    }

    private String sanitizeForUrl(String value) {
        if (value == null || value.isBlank()) {
            return "Unknown";
        }
        return value.trim().replaceAll("\\s+", "+");
    }

    // ...custom exception
    public static class BookNotFoundException extends RuntimeException {
        public BookNotFoundException(Long id) {
            super("Book not found: " + id);
        }
    }
}




