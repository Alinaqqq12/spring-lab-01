# Lab 13 - Performance and Concurrency

Student: Alina Urkenchibaeva
Group: 2406-IS
Variant: 2

## Configuration

- Java 21
- Spring Boot 4.1.1
- Redis cache TTL: 10 minutes
- Simulated delay: 250 ms
- Tomcat platform threads: 20
- Scheduled fixed delay: 60000 ms
- Load generator: oha
- Warm-up: 500 requests, concurrency 50
- Measurement: 2000 requests, concurrency 200

## Task 1 - Redis Cache

BookService.byId caches serializable BookResponse DTOs.
Redis PING: PONG.
Cache key: books::1.
Observed remaining TTL: 477 seconds.
Write operations use cache eviction annotations.

## Task 2 - Async

| Mode | Response time (seconds) |
|---|---:|
| Synchronous | 2.076530 |
| Asynchronous | 0.033270 |
| Self-invocation | 2.031969 |

Async reduced HTTP response time by approximately 62.4 times.
Self-invocation bypasses the Spring proxy and executes synchronously.

## Task 3 - Scheduling

Expired tokens are stored in a Redis sorted set.
The scheduled job removes expired entries every 60 seconds.

Before cleanup: expired-demo and valid-demo.
After cleanup: valid-demo.

This is a demonstration token store, not a production JWT store.

## Task 4 and Task 5 - Performance

Theoretical platform-thread throughput:
20 / 0.25 = 80 requests per second.

| Configuration | Concurrency | Requests/sec | p50 (ms) | p99 (ms) | Errors |
|---|---:|---:|---:|---:|---:|
| MVC Platform Threads | 200 | 75.1071 | 2939.9 | 3433.3 | 0 |
| MVC Virtual Threads | 200 | 656.7175 | 267.4172 | 776.0144 | 0 |
| WebFlux Mono.delay | 200 | 685.9665 | 263.2266 | 420.0988 | 0 |
| WebFlux Blocking | 200 | 30.1188 | 6309.2 | 33412.1 | 0 |
| WebFlux BoundedElastic | 200 | 272.4282 | 528.5 | 1573.1 | 0 |

## Analysis

1. According to Little's Law, throughput depends on concurrency and response time; 20 platform threads with a 250 ms service time provide a theoretical ceiling of 80 requests per second.
2. Platform threads achieved 75.1071 requests per second, approximately 93.88% of the theoretical ceiling.
3. Virtual threads improved throughput by allowing sleeping requests to release carrier threads.
4. WebFlux Mono.delay achieved the highest throughput because it did not block event-loop threads.
5. Blocking the event loop reduced throughput significantly, while boundedElastic improved it approximately nine times.

## Recommendation

Virtual threads are suitable for traditional blocking MVC applications.
WebFlux is suitable for fully non-blocking workloads.
Unavoidable blocking operations should be moved to boundedElastic.

## Reproduction

MVC endpoint: http://localhost:8080/api/slow
WebFlux endpoints:
- http://localhost:8081/slow
- http://localhost:8081/blocking
- http://localhost:8081/fixed

The /fixed endpoint preserves the corrected blocking implementation
for comparison during the defense.

Load commands:

oha -n 500 -c 50 URL
oha -n 2000 -c 200 URL

MVC performance measurements used temporary GET permissions.
Raw measurement results are stored in the docs directory.
