// LAB13 Sembai Aida IT1-2406-IS | Task 1: variant 6 - CatalogueService.search cached in Redis
package kz.iitu.springlab.catalogue;

import kz.iitu.springlab.catalog.BookNotFoundException;
import kz.iitu.springlab.catalog.BookRepository;
import kz.iitu.springlab.entity.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@CacheConfig(cacheNames = CatalogueService.CACHE)
public class CatalogueService {

    public static final String CACHE = "catalogueSearch";
    private static final Logger log = LoggerFactory.getLogger(CatalogueService.class);

    private final BookRepository books;

    public CatalogueService(BookRepository books) {
        this.books = books;
    }

    // Cached read: the key is the search text, the value is a list of DTOs
    @Cacheable(key = "#query", unless = "#result == null")
    @Transactional(readOnly = true)
    public List<BookDto> search(String query) {
        log.info("cache MISS for search '{}' -> querying the database", query);
        return books.findByTitleContainingIgnoreCaseOrderByTitle(query).stream()
                .map(BookDto::from)
                .toList();
    }

    // Write path: a new title changes the results of many searches -> evict all search entries
    @CacheEvict(allEntries = true)
    @Transactional
    public BookDto rename(long id, String newTitle) {
        Book book = books.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book with id " + id + " not found"));
        book.setTitle(newTitle);
        return BookDto.from(book);
    }
}