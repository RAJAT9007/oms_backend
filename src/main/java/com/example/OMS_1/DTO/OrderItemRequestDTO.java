package com.example.OMS_1.DTO;

import lombok.Data;

import java.util.UUID;

@Data
public class OrderItemRequestDTO {
    private UUID productId;
    private Integer quantity;
}