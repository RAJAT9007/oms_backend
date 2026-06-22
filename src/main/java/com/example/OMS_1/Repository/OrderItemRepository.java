package com.example.OMS_1.Repository;

import com.example.OMS_1.Entity.OrderItemsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderItemRepository extends JpaRepository<OrderItemsEntity, UUID> {
}
