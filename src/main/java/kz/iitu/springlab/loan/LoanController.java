// LAB13 Sembai Aida IT1-2406-IS | Task 2: endpoints that trigger the loan receipt PDF
package kz.iitu.springlab.loan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private static final Logger log = LoggerFactory.getLogger(LoanController.class);

    private final LoanReceiptService receipts;

    public LoanController(LoanReceiptService receipts) {
        this.receipts = receipts;
    }

    // BEFORE: synchronous, the response waits ~2 s
    @PostMapping("/{loanId}/receipt/sync")
    public Map<String, Object> receiptSync(@PathVariable long loanId) {
        log.info("receipt requested (sync) for loan {} on {}", loanId, Thread.currentThread().getName());
        receipts.generateReceiptPdfNow(loanId);
        return Map.of("loanId", loanId, "mode", "sync", "requestThread", Thread.currentThread().getName());
    }

    // AFTER: @Async through the Spring proxy, the response returns in milliseconds
    @PostMapping("/{loanId}/receipt")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, Object> receiptAsync(@PathVariable long loanId) {
        log.info("receipt requested (async) for loan {} on {}", loanId, Thread.currentThread().getName());
        receipts.generateReceiptPdf(loanId);
        return Map.of("loanId", loanId, "mode", "async", "requestThread", Thread.currentThread().getName());
    }

    // BROKEN ON PURPOSE: the service calls its own @Async method via "this"
    @PostMapping("/{loanId}/receipt/self-invocation")
    public Map<String, Object> receiptSelfInvocation(@PathVariable long loanId) {
        log.info("receipt requested (self-invocation) for loan {} on {}", loanId, Thread.currentThread().getName());
        receipts.generateReceiptPdfViaThis(loanId);
        return Map.of("loanId", loanId, "mode", "self-invocation", "requestThread", Thread.currentThread().getName());
    }
}