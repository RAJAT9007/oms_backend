package com.example.OMS_1.Repository;

import com.example.OMS_1.Entity.InventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryRepository extends JpaRepository<InventoryEntity, UUID> {
    Optional<InventoryEntity> findByProduct_Id(UUID product_id);

    @org.springframework.data.jpa.repository.Query("SELECT COUNT(i) FROM InventoryEntity i WHERE i.availableQuantity <= i.reorderLevel")
    long countLowStockItems();
}
