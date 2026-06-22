package com.example.OMS_1.DTO;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class InventoryResponseDTO {

    private UUID productId;
    private String productName;
    private Integer availableQuantity;
    private Integer reservedQuantity;
    private Integer reorderLevel;

}
