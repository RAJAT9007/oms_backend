package com.example.OMS_1.DTO;

import com.example.OMS_1.enums.ProductStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponseDTO {
    private UUID id;
    private String name;
    private String description;
    private BigDecimal price;
    private String sku;
    private ProductStatus status;
    private String categoryName;
    private LocalDateTime createdAt;
    private UUID managerId;
    private String managerName;
}
