package kz.iitu.springlab.lab13;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class ExpiredTokenService {

    private static final Logger log =
            LoggerFactory.getLogger(ExpiredTokenService.class);

    private static final String KEY = "lab13:tokens";

    private final StringRedisTemplate redis;

    public ExpiredTokenService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public void addToken(String token, Instant expiresAt) {
        redis.opsForZSet().add(
                KEY, token, expiresAt.toEpochMilli()
        );
    }

    @Scheduled(fixedDelay = 60000)
    public void purgeExpiredTokens() {
        Long removed = redis.opsForZSet().removeRangeByScore(
                KEY, Double.NEGATIVE_INFINITY,
                Instant.now().toEpochMilli()
        );

        log.info("Expired token purge: removed={}, thread={}",
                removed, Thread.currentThread().getName());
    }
}
