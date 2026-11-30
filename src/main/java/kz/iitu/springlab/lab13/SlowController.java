package kz.iitu.springlab.lab13;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@Profile("perf")
public class SlowController {

    @GetMapping("/api/slow")
    public Map<String, Object> slow() throws InterruptedException {
        Thread.sleep(250);

        return Map.of(
                "delayMs", 250,
                "thread", Thread.currentThread().getName(),
                "virtual", Thread.currentThread().isVirtual()
        );
    }
}
