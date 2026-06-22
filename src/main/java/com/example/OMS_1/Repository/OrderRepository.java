package com.example.OMS_1.Repository;

import com.example.OMS_1.Entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {
    @Override
    Optional<OrderEntity> findById(UUID id);

    List<OrderEntity> findByCustomer_IdOrderByCreatedAtDesc(UUID customerId);

    List<OrderEntity> findByShippingAddress_Id(UUID shippingAddressId);

    @org.springframework.data.jpa.repository.Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM OrderEntity o WHERE o.orderStatus <> com.example.OMS_1.enums.OrderStatus.CANCELLED")
    java.math.BigDecimal sumTotalAmountByOrderStatusNotCancelled();

    @org.springframework.data.jpa.repository.Query("SELECT o.orderStatus, COUNT(o) FROM OrderEntity o GROUP BY o.orderStatus")
    List<Object[]> countOrdersByStatus();

    List<OrderEntity> findTop5ByOrderByCreatedAtDesc();

    @org.springframework.data.jpa.repository.Query("SELECT o.createdAt, o.totalAmount FROM OrderEntity o WHERE o.orderStatus <> com.example.OMS_1.enums.OrderStatus.CANCELLED AND o.createdAt IS NOT NULL")
    List<Object[]> findRevenueDataPoints();
}
