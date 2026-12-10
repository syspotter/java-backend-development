package com.example.shop;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Stands in for a remote shipping service. Its mode decides how it answers: ok, fail or slow.
@RestController
@RequestMapping("/fake-shipping")
public class FakeShippingService {

    private static final Logger log = LoggerFactory.getLogger(FakeShippingService.class);

    private final AtomicReference<String> mode = new AtomicReference<>("ok");
    private final AtomicInteger requests = new AtomicInteger();

    @PostMapping("/mode/{mode}")
    String setMode(@PathVariable String mode) {
        this.mode.set(mode);
        return "mode=" + mode;
    }

    @GetMapping("/quotes")
    ResponseEntity<Map<String, Integer>> quote(@RequestParam String pincode) throws InterruptedException {
        String current = mode.get();
        log.info("fake shipping: request {} for {} in mode {}", requests.incrementAndGet(), pincode, current);
        return switch (current) {
            case "fail" -> ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
            case "slow" -> {
                Thread.sleep(1500);
                yield ResponseEntity.ok(Map.of("days", 3));
            }
            default -> ResponseEntity.ok(Map.of("days", 2));
        };
    }
}
