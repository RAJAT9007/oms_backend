package com.example.OMS_1.Repository;

import com.example.OMS_1.Entity.InventoryLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InventoryLogRepository extends JpaRepository<InventoryLogEntity, UUID> {
    List<InventoryLogEntity> findByProductIdOrderByTimestampDesc(UUID productId);
}
