package com.example.shop;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Reports what the JVM sees, to show how a container's limits reach Java.
@RestController
public class InfoController {

    private final String greeting;

    public InfoController(@Value("${shop.greeting}") String greeting) {
        this.greeting = greeting;
    }

    @GetMapping("/api/info")
    public Info info() throws UnknownHostException {
        Runtime runtime = Runtime.getRuntime();
        return new Info(
                greeting,
                InetAddress.getLocalHost().getHostName(),
                System.getProperty("user.name"),
                Runtime.version().toString(),
                runtime.availableProcessors(),
                runtime.maxMemory() / (1024 * 1024));
    }

    public record Info(String greeting, String host, String user, String java,
                       int processors, long maxHeapMb) {
    }
}
