package com.example.orderservice_demoprj.controller;

import com.example.orderservice_demoprj.dto.request.CreateOrderRequest;
import com.example.orderservice_demoprj.dto.response.ApiResponse;
import com.example.orderservice_demoprj.dto.response.OrderResponse;
import com.example.orderservice_demoprj.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrdersByUserId(userId));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @PathVariable Long orderId,
            @RequestHeader(value = "X-User-Id", required = false) Long requestUserId) {

        OrderResponse order = orderService.getOrderById(orderId);

        if (requestUserId != null && !requestUserId.equals(order.getUserId())) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error(403, "Forbidden"));
        }

        return ResponseEntity.ok(ApiResponse.success(order));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody CreateOrderRequest request) {

        return ResponseEntity.ok(ApiResponse.success(orderService.createOrder(userId, request)));
    }
}
