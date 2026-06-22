package com.example.OMS_1.Repository;

import com.example.OMS_1.Entity.ShippingAddressesEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShippingAddressRepository extends JpaRepository <ShippingAddressesEntity, UUID> {
    Optional<ShippingAddressesEntity> findById(UUID id);
    List<ShippingAddressesEntity> findByUserId_Id(UUID userId);
}
