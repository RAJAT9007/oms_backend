package com.example.OMS_1.DTO;

import com.example.OMS_1.Entity.CategoryEntity;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProductRequestDTO {
    private UUID categoryId;
    private String name;
    private String description;
    private BigDecimal price;
    private UUID managerId;
}
