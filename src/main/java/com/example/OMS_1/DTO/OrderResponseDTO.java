package com.example.OMS_1.DTO;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDTO {
    private UUID orderId;
    private String customerName;
    private BigDecimal totalAmount;
    private String orderStatus;
    private String paymentStatus;
    private List<OrderItemResponseDTO> items;
    private UserResponseDTO customer;
    private ShippingAddressResponseDTO shippingAddress;
    private java.time.LocalDateTime createdAt;
}
