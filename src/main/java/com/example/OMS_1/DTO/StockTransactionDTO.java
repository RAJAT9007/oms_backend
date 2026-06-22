package com.example.OMS_1.DTO;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class StockTransactionDTO {
    private String transactionId;
    private UUID productId;
    private String productName;
    private String type; // INITIAL, RESTOCK, REDUCTION, SALE, ADJUSTMENT
    private Integer quantity;
    private Integer resultingQuantity;
    private LocalDateTime timestamp;
    private String reference;
}
