package com.example.userservice_demoprj.service;

import com.example.userservice_demoprj.client.OrderClient;
import com.example.userservice_demoprj.dto.response.ApiResponse;
import com.example.userservice_demoprj.dto.response.OrderResponse;
import com.example.userservice_demoprj.dto.response.UserOrdersResponse;
import com.example.userservice_demoprj.entity.User;
import com.example.userservice_demoprj.repository.UserRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final OrderClient orderClient;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    // Eager-init: tạo CB instance ngay khi bean khởi động
    // để health indicator có dữ liệu ngay từ đầu (không cần chờ request đầu tiên)
    @PostConstruct
    public void initCircuitBreaker() {
        circuitBreakerRegistry.circuitBreaker("orderService");
        log.info("CircuitBreaker 'orderService' initialized — state: {}",
                circuitBreakerRegistry.circuitBreaker("orderService").getState());
    }

    @CircuitBreaker(name = "orderService", fallbackMethod = "getUserOrdersFallback")
    public ApiResponse<UserOrdersResponse> getUserOrders(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<OrderResponse> orders = orderClient.getOrdersByUserId(userId);
        return ApiResponse.success(new UserOrdersResponse(user.getId(), orders));
    }

    /**
     * Fallback được gọi khi circuit breaker OPEN hoặc có exception.
     */
    public ApiResponse<UserOrdersResponse> getUserOrdersFallback(Long userId, Throwable ex) {
        log.warn("Circuit breaker fallback triggered for userId={}, reason: {}", userId, ex.getMessage());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ApiResponse.error(503,
                "Order service is unavailable. Please try again later.",
                new UserOrdersResponse(user.getId(), List.of()));
    }
}
