package com.example.userservice_demoprj.client;

import com.example.userservice_demoprj.dto.response.OrderResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "order-service", url = "${order-service.url:http://localhost:8082}")
public interface OrderClient {
    @GetMapping("/orders/user/{userId}")
    List<OrderResponse> getOrdersByUserId(@PathVariable("userId") Long userId);
}
