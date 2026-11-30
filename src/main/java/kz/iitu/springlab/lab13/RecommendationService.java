package kz.iitu.springlab.lab13;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class RecommendationService {

    private static final Logger log =
            LoggerFactory.getLogger(RecommendationService.class);

    public void refreshSync(long bookId) {
        log.info("Refreshing recommendations for book {} on {}",
                bookId, Thread.currentThread().getName());

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }

        log.info("Recommendations refreshed for book {}", bookId);
    }

    @Async
    public CompletableFuture<Void> refreshAsync(long bookId) {
        refreshSync(bookId);
        return CompletableFuture.completedFuture(null);
    }

    public void refreshSelfInvocation(long bookId) {
        refreshAsync(bookId);
    }
}
