// LAB13 Sembai Aida IT1-2406-IS | Task 1: cached DTO (never the JPA entity)
package kz.iitu.springlab.catalogue;

import kz.iitu.springlab.entity.Book;

import java.io.Serializable;

// Serializable: the default Redis serializer stores cached values with Java serialization
public record BookDto(Long id, String title, String author, Integer year, String genre) implements Serializable {

    static BookDto from(Book book) {
        String authorName = book.getAuthor() != null ? book.getAuthor().getName() : null;
        return new BookDto(book.getId(), book.getTitle(), authorName, book.getYear(), book.getGenre());
    }
}