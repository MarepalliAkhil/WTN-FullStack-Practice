package com.wipro.studentservice.controller;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

// Exercise 5 (Day 11): a simple way to watch the state: CLOSED, OPEN or HALF_OPEN
@RestController
public class CircuitBreakerStateController {

    private final CircuitBreakerRegistry registry;

    public CircuitBreakerStateController(CircuitBreakerRegistry registry) {
        this.registry = registry;
    }

    @GetMapping("/students/circuit-breaker")
    public Map<String, Object> state() {
        CircuitBreaker cb = registry.circuitBreaker("courseService");
        CircuitBreaker.Metrics m = cb.getMetrics();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", cb.getName());
        body.put("state", cb.getState().name());
        body.put("failureRatePercent", m.getFailureRate());
        body.put("bufferedCalls", m.getNumberOfBufferedCalls());
        body.put("failedCalls", m.getNumberOfFailedCalls());
        body.put("notPermittedCalls", m.getNumberOfNotPermittedCalls());
        return body;
    }
}
