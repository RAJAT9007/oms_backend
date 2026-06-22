package com.example.OMS_1.DTO;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDTO {

    private UUID customerId;

    private UUID shippingAddressId;

    private List<OrderItemRequestDTO> items;
}
