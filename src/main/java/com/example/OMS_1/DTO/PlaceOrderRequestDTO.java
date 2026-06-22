package com.example.OMS_1.DTO;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class PlaceOrderRequestDTO {
    private UUID shippingAddressId;
    private List<OrderItemRequestDTO> items;
}
