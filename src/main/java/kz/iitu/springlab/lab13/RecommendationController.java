package kz.iitu.springlab.lab13;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private static final Logger log =
            LoggerFactory.getLogger(RecommendationController.class);

    private final RecommendationService service;

    public RecommendationController(RecommendationService service) {
        this.service = service;
    }

    @GetMapping("/sync/{id}")
    public Map<String, Object> sync(@PathVariable long id) {
        log.info("SYNC caller: {}", Thread.currentThread().getName());
        service.refreshSync(id);
        return Map.of("mode", "sync", "bookId", id);
    }

    @GetMapping("/async/{id}")
    public Map<String, Object> async(@PathVariable long id) {
        log.info("ASYNC caller: {}", Thread.currentThread().getName());
        service.refreshAsync(id);
        return Map.of("mode", "async", "bookId", id);
    }

    @GetMapping("/self/{id}")
    public Map<String, Object> self(@PathVariable long id) {
        log.info("SELF caller: {}", Thread.currentThread().getName());
        service.refreshSelfInvocation(id);
        return Map.of("mode", "self-invocation", "bookId", id);
    }
}
