package com.example.OMS_1.Repository;

import com.example.OMS_1.Entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, UUID> {
    @Override
    Optional<ProductEntity> findById(UUID id);

    @org.springframework.data.jpa.repository.Query("SELECT p FROM ProductEntity p JOIN FETCH p.category")
    java.util.List<ProductEntity> findAllWithCategory();

    @org.springframework.data.jpa.repository.Query(
        value = "SELECT p FROM ProductEntity p JOIN FETCH p.category WHERE " +
                "(:managerId IS NULL OR p.manager.id = :managerId) AND " +
                "(:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
                "(:categoryName IS NULL OR p.category.name = :categoryName) AND " +
                "(:status IS NULL OR p.status = :status)",
        countQuery = "SELECT count(p) FROM ProductEntity p WHERE " +
                "(:managerId IS NULL OR p.manager.id = :managerId) AND " +
                "(:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
                "(:categoryName IS NULL OR p.category.name = :categoryName) AND " +
                "(:status IS NULL OR p.status = :status)"
    )
    org.springframework.data.domain.Page<ProductEntity> findProductsFiltered(
            @org.springframework.data.repository.query.Param("managerId") UUID managerId,
            @org.springframework.data.repository.query.Param("search") String search,
            @org.springframework.data.repository.query.Param("categoryName") String categoryName,
            @org.springframework.data.repository.query.Param("status") com.example.OMS_1.enums.ProductStatus status,
            org.springframework.data.domain.Pageable pageable
    );
}
