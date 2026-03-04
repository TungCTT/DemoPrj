package com.example.userservice_demoprj.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Expose circuit breaker state tại /actuator/circuitbreakers
 * (được route qua API Gateway nhờ existing route /actuator/**)
 *
 * Response structure để dashboard.js parse được qua extractCBState:
 * {
 *   "status": "UP",
 *   "components": {
 *     "orderService": {
 *       "status": "UP",
 *       "details": { "state": "CLOSED", ... }
 *     }
 *   }
 * }
 */
@RestController
@RequestMapping("/actuator/circuitbreakers")
@RequiredArgsConstructor
public class CircuitBreakerHealthConfig {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    @GetMapping
    public Map<String, Object> getCircuitBreakersHealth() {
        Map<String, Object> components = new LinkedHashMap<>();

        circuitBreakerRegistry.getAllCircuitBreakers().forEach(cb -> {
            CircuitBreaker.Metrics m = cb.getMetrics();

            Map<String, Object> details = new LinkedHashMap<>();
            details.put("state", cb.getState().name());
            details.put("failureRate", m.getFailureRate() + "%");
            details.put("slowCallRate", m.getSlowCallRate() + "%");
            details.put("bufferedCalls", m.getNumberOfBufferedCalls());
            details.put("failedCalls", m.getNumberOfFailedCalls());
            details.put("successfulCalls", m.getNumberOfSuccessfulCalls());

            Map<String, Object> cbEntry = new LinkedHashMap<>();
            cbEntry.put("status", stateToStatus(cb.getState()));
            cbEntry.put("details", details);
            components.put(cb.getName(), cbEntry);
        });

        String overallStatus = components.values().stream()
                .map(v -> ((Map<?, ?>) v).get("status").toString())
                .anyMatch("DOWN"::equals) ? "DOWN" : "UP";

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", overallStatus);
        result.put("components", components);
        return result;
    }

    private static String stateToStatus(CircuitBreaker.State state) {
        return switch (state) {
            case CLOSED -> "UP";
            case HALF_OPEN -> "UNKNOWN";
            default -> "DOWN"; // OPEN, FORCED_OPEN, DISABLED
        };
    }
}
