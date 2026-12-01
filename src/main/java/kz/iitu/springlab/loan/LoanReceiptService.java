// LAB13 Sembai Aida IT1-2406-IS | Task 2: variant 6 - loan receipt PDF generated asynchronously
package kz.iitu.springlab.loan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

@Service
public class LoanReceiptService {

    private static final Logger log = LoggerFactory.getLogger(LoanReceiptService.class);

    // AFTER: runs on a thread of the async- pool; takes the loan id, not the entity
    @Async
    public CompletableFuture<Void> generateReceiptPdf(long loanId) {
        log.info("generating receipt PDF for loan {} on {}", loanId, Thread.currentThread().getName());
        renderPdf();
        log.info("receipt PDF for loan {} is ready on {}", loanId, Thread.currentThread().getName());
        return CompletableFuture.completedFuture(null);
    }

    // BEFORE: the same work done synchronously on the request thread
    public void generateReceiptPdfNow(long loanId) {
        log.info("generating receipt PDF for loan {} synchronously on {}", loanId, Thread.currentThread().getName());
        renderPdf();
    }

    // BROKEN ON PURPOSE: self-invocation - "this" is not the Spring proxy, so @Async is ignored
    public void generateReceiptPdfViaThis(long loanId) {
        log.info("self-invocation: calling this.generateReceiptPdf({}) on {}", loanId, Thread.currentThread().getName());
        this.generateReceiptPdf(loanId);
    }

    private void renderPdf() {
        try {
            Thread.sleep(Duration.ofSeconds(2)); // stands in for rendering the PDF
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}