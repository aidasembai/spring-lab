# LAB13 Sembai Aida IT1-2406-IS - evidence (variant 6)

Variant 6: delay 200 ms, Tomcat pool 20, concurrency 150. Load generator: oha -n 2000 -c 150 after a warm-up of oha -n 500 -c 50. Machine: 8 CPU cores, Java 25, Spring Boot 3.5.16.

| Configuration | Concurrency | req/s | p50, ms | p99, ms | Errors |
|---|---|---|---|---|---|
| MVC, platform threads (pool of 20) | 150 | 93.3915 | 1734.6 | 2919.9 | 0 |
| MVC, virtual threads | 150 | 684.2909 | 204.9094 | 229.1598 | 0 |
| WebFlux, Mono.delay | 150 | 701.9165 | 201.6884 | 220.7773 | 0 |
| WebFlux, Thread.sleep on the event loop | 150 | 38.6265 | 3850.9 | 13379.9 | 0 |
| WebFlux, sleep on boundedElastic | 150 | 352.7049 | 401.3 | 1009.9 | 0 |

Ceiling computed in task 4 (platform threads, Little's law: throughput = threads / latency): 20 / 0.2 s = 100 req/s.

## Explanation (Little's law)

1. 20 Tomcat platform threads that each hold a request for 0.2 s can serve at most 20 / 0.2 = 100 req/s; we measured 93.4 req/s, so the pool was the bottleneck and the other 130 concurrent requests waited in the queue, which raised p50 to 1734.6 ms.
2. With virtual threads a sleeping request no longer occupies an OS thread, so the limit becomes the client concurrency, 150 / 0.2 = 750 req/s, and we measured 684.3 req/s (91%) with p50 close to the 200 ms delay.
3. WebFlux with a non-blocking Mono.delay reached 701.9 req/s, almost the same as virtual threads, because in both models waiting does not hold a platform thread.
4. Thread.sleep on the Netty event loop collapsed throughput to 38.6 req/s, which matches 8 event-loop threads / 0.2 s = 40 req/s on this 8-core machine.
5. Moving the sleep to Schedulers.boundedElastic restored throughput to 352.7 req/s, close to the limit of its 80 threads (10 x 8 cores) / 0.2 s = 400 req/s, so it is a workaround for legacy blocking code, not a replacement for a non-blocking call.

What surprised us: the /blocking p99 of 13379.9 ms is much higher than its p50 of 3850.9 ms; p50 matches about 150 / 8 = 19 requests queued on one event loop x 0.2 s = 3.8 s, so the long tail most likely comes from connections being spread unevenly across the 8 event loops.
