// LAB13 Sembai Aida IT1-2406-IS | Task 4: endpoint that only waits (variant 6: 200 ms)
package kz.iitu.springlab.perf;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class SlowController {

    @GetMapping("/api/slow")
    public Map<String, Object> slow() throws InterruptedException {
        Thread.sleep(200); // variant 6 delay
        return Map.of("ok", true,
                "thread", Thread.currentThread().toString());
    }
}