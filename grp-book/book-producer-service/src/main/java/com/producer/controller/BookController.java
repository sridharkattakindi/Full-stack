package com.producer.controller;

import com.producer.dto.CreateBookRequest;
import com.producer.model.Book;
import com.producer.service.BookService;
import com.producer.service.BookService.BookNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "http://localhost:3000")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    public List<Book> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getById(@PathVariable Long id) {
        try {
            Book book = service.findById(id);
            return ResponseEntity.ok(book);
        } catch (BookNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            service.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (BookNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<Book> activate(@PathVariable Long id) {
        try {
            Book updated = service.setActive(id, true);
            return ResponseEntity.ok(updated);
        } catch (BookNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Book> deactivate(@PathVariable Long id) {
        try {
            Book updated = service.setActive(id, false);
            return ResponseEntity.ok(updated);
        } catch (BookNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    // Return favourite books at /api/books/favourites
    @GetMapping("/favourites")
    public List<Book> getFavourites() {
        return service.findFavourites();
    }

    @PostMapping("/{id}/favourite")
    public ResponseEntity<Book> favourite(@PathVariable Long id) {
        try {
            Book updated = service.setFavourite(id, true);
            return ResponseEntity.ok(updated);
        } catch (BookNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/unfavourite")
    public ResponseEntity<Book> unfavourite(@PathVariable Long id) {
        try {
            Book updated = service.setFavourite(id, false);
            return ResponseEntity.ok(updated);
        } catch (BookNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Book> addBook(@RequestBody CreateBookRequest request) {
        Book savedBook = service.create(request);
        return ResponseEntity.status(201).body(savedBook);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable Long id, @RequestBody Book book) {
        try {
            Book updatedBook = service.update(id, book);
            return ResponseEntity.ok(updatedBook);
        } catch (BookNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }
}


