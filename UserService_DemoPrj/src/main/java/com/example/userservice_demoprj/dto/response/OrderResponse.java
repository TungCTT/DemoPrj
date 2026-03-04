package com.example.userservice_demoprj.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class OrderResponse {
    private Long id;
    private Long userId;
    private String productName;
    private int quantity;
    private double price;
    private String status;
}
