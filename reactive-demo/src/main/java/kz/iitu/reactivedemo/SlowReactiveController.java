// LAB13 Sembai Aida IT1-2406-IS | Task 5: same 200 ms delay (variant 6), three implementations
package kz.iitu.reactivedemo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;

@RestController
class SlowReactiveController {

    // non-blocking: Mono.delay schedules a timer, no thread waits for the 200 ms
    @GetMapping("/slow")
    Mono<Map<String, Object>> slow() {
        return Mono.delay(Duration.ofMillis(200))
                .map(t -> Map.<String, Object>of("ok", true,
                        "thread", Thread.currentThread().getName()));
    }

    // the mistake: Thread.sleep blocks the event-loop thread for 200 ms
    @GetMapping("/blocking")
    Mono<Map<String, Object>> blocking() throws InterruptedException {
        Thread.sleep(200);
        return Mono.just(Map.<String, Object>of("ok", true,
                "thread", Thread.currentThread().getName()));
    }

    // the fix: the same sleep, moved off the event loop to Reactor's boundedElastic scheduler
    @GetMapping("/blocking-fixed")
    Mono<Map<String, Object>> blockingFixed() {
        return Mono.fromCallable(() -> {
                    Thread.sleep(200);
                    return Map.<String, Object>of("ok", true,
                            "thread", Thread.currentThread().getName());
                })
                .subscribeOn(Schedulers.boundedElastic());
    }
}
