package kz.iitu.springlab.service;

import kz.iitu.springlab.catalog.BookNotFoundException;
import kz.iitu.springlab.catalog.BookRepository;
import kz.iitu.springlab.catalog.DuplicateTitleException;
import kz.iitu.springlab.catalog.Genre;
import kz.iitu.springlab.catalogue.CatalogueService;
import kz.iitu.springlab.entity.Book;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BookService {

    private final BookRepository repository;
    // Storage for idempotency (key -> created book)
    private final Map<String, Book> idempotencyStore = new ConcurrentHashMap<>();

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    // Pagination with an optional genre filter (genre as String)
    public Page<Book> find(String genre, Pageable pageable) {
        if (genre != null && !genre.isBlank()) {
            return repository.findByGenre(genre, pageable);
        }
        return repository.findAll(pageable);
    }

    // Overload for callers that pass the Genre enum
    public Page<Book> find(Genre genre, Pageable pageable) {
        if (genre != null) {
            return repository.findByGenre(genre.name(), pageable);
        }
        return repository.findAll(pageable);
    }

    // Old findAll kept for backward compatibility
    public List<Book> findAll(String author) {
        List<Book> all = repository.findAll();
        if (author == null || author.isBlank()) {
            return all;
        }
        return all.stream()
                .filter(b -> b.getAuthor() != null
                        && b.getAuthor().getName() != null
                        && b.getAuthor().getName().toLowerCase().contains(author.toLowerCase()))
                .toList();
    }

    public Optional<Book> findById(long id) {
        return repository.findById(id);
    }

    // LAB13: every write path evicts the catalogue search cache
    @CacheEvict(cacheNames = CatalogueService.CACHE, allEntries = true)
    public Book create(Book book, String idempotencyKey) {
        // Idempotency: return the previously created book for a repeated key
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            if (idempotencyStore.containsKey(idempotencyKey)) {
                return idempotencyStore.get(idempotencyKey);
            }
        }

        // Duplicate check by title and author
        boolean duplicateExists = repository.findAll().stream()
                .anyMatch(b -> b.getTitle() != null
                        && b.getAuthor() != null
                        && b.getAuthor().getName() != null
                        && book.getAuthor() != null
                        && book.getAuthor().getName() != null
                        && b.getTitle().equalsIgnoreCase(book.getTitle())
                        && b.getAuthor().getName().equalsIgnoreCase(book.getAuthor().getName()));

        if (duplicateExists) {
            throw new DuplicateTitleException("Book with title '" + book.getTitle() + "' already exists");
        }

        Book savedBook = repository.save(book);

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            idempotencyStore.put(idempotencyKey, savedBook);
        }

        return savedBook;
    }

    // LAB13: annotated too - create(book) calls create(book, null) on "this",
    // and a self-invocation bypasses the cache proxy
    @CacheEvict(cacheNames = CatalogueService.CACHE, allEntries = true)
    public Book create(Book book) {
        return create(book, null);
    }

    @CacheEvict(cacheNames = CatalogueService.CACHE, allEntries = true)
    public Book update(long id, Book book) {
        Book existingBook = repository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book with id " + id + " not found"));

        existingBook.setTitle(book.getTitle());
        existingBook.setAuthor(book.getAuthor());
        existingBook.setYear(book.getYear());
        existingBook.setGenre(book.getGenre());

        return repository.save(existingBook);
    }

    @CacheEvict(cacheNames = CatalogueService.CACHE, allEntries = true)
    public void delete(long id) {
        if (repository.findById(id).isEmpty()) {
            throw new BookNotFoundException("Book with id " + id + " not found");
        }
        repository.deleteById(id);
    }
}