package com.example.orderservice_demoprj.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateOrderRequest {
    private String productName;
    private Integer quantity;
    private Double price;
}
