package kz.iitu.reactive;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;

@RestController
public class SlowController {

    private Map<String, Object> response() {
        return Map.of(
                "delayMs", 250,
                "thread", Thread.currentThread().getName()
        );
    }

    @GetMapping("/slow")
    public Mono<Map<String, Object>> slow() {
        return Mono.delay(Duration.ofMillis(250))
                .map(value -> response());
    }

    @GetMapping("/blocking")
    public Mono<Map<String, Object>> blocking() {
        return Mono.fromCallable(() -> {
            Thread.sleep(250);
            return response();
        });
    }

    @GetMapping("/fixed")
    public Mono<Map<String, Object>> fixed() {
        return Mono.fromCallable(() -> {
            Thread.sleep(250);
            return response();
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
