package com.example.OMS_1.DTO;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentVerifyRequestDTO {
    private UUID orderId;
    private String sessionId;
}
