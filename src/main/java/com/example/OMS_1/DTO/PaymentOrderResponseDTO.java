package com.example.OMS_1.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentOrderResponseDTO {
    private String sessionId;
    private String sessionUrl;
    private String publishableKey;
    private boolean isMock;
}
