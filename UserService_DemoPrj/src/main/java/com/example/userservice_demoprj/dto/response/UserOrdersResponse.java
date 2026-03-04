package com.example.userservice_demoprj.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class UserOrdersResponse {
    private Long userId;
    private List<OrderResponse> orders;
}
