package com.example.OMS_1.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "inventory_logs")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "type", nullable = false)
    private String type; // INITIAL, RESTOCK, REDUCTION, SALE, ADJUSTMENT

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "resulting_quantity", nullable = false)
    private Integer resultingQuantity;

    @CreationTimestamp
    @Column(name = "timestamp", updatable = false)
    private LocalDateTime timestamp;

    @Column(name = "reference")
    private String reference;
}
