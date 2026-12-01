// LAB13 Sembai Aida IT1-2406-IS | Task 1: endpoints for the cache demo
package kz.iitu.springlab.catalogue;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalogue")
public class CatalogueController {

    private final CatalogueService catalogue;

    public CatalogueController(CatalogueService catalogue) {
        this.catalogue = catalogue;
    }

    // GET /api/catalogue/search?q=...
    @GetMapping("/search")
    public List<BookDto> search(@RequestParam("q") String query) {
        return catalogue.search(query);
    }

    // PATCH /api/catalogue/books/{id}?title=...  (update -> evicts the search cache)
    @PatchMapping("/books/{id}")
    public BookDto rename(@PathVariable long id, @RequestParam String title) {
        return catalogue.rename(id, title);
    }
}