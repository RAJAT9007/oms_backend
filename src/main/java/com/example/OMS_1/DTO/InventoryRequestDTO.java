package com.example.OMS_1.DTO;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InventoryRequestDTO {
    private UUID productId;
    private Integer quantity;
    private Integer reorderLevel;
}
