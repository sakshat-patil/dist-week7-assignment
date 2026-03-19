package com.example.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
public class GreetingController {

    @Value("${server.port}")
    private int port;

    @Value("${eureka.instance.instance-id:unknown}")
    private String instanceId;

    @GetMapping("/greet")
    public Map<String, Object> greet() {
        return Map.of(
            "message", "Hello from Greeting Service!",
            "instanceId", instanceId,
            "port", port,
            "timestamp", LocalDateTime.now().toString()
        );
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "instanceId", instanceId);
    }
}
