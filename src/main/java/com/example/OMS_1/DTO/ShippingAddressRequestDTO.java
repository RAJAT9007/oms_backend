package com.example.OMS_1.DTO;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ShippingAddressRequestDTO {
    private UUID userId;
    private String fullAddress;
    private String city;
    private String state;
    private String postalCode;
    private String country;
}
