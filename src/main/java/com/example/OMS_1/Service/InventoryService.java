package com.example.OMS_1.Service;

import com.example.OMS_1.DTO.InventoryRequestDTO;
import com.example.OMS_1.DTO.InventoryResponseDTO;
import com.example.OMS_1.DTO.StockTransactionDTO;
import com.example.OMS_1.Entity.InventoryEntity;
import com.example.OMS_1.Repository.InventoryRepository;
import com.example.OMS_1.Repository.ProductRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import com.example.OMS_1.Entity.UserEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final com.example.OMS_1.Repository.InventoryLogRepository inventoryLogRepository;

    public InventoryService(InventoryRepository inventoryRepository,
            ProductRepository productRepository,
            com.example.OMS_1.Repository.InventoryLogRepository inventoryLogRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.inventoryLogRepository = inventoryLogRepository;
    }

    private UserEntity getLoggedInUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            return null;
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof com.example.OMS_1.Security.CustomUserDetails) {
            return ((com.example.OMS_1.Security.CustomUserDetails) principal).getUserEntity();
        }
        return null;
    }

    private void validateManagerAccess(InventoryEntity inventory) {
        UserEntity loggedInUser = getLoggedInUser();
        if (loggedInUser != null && loggedInUser.getRole() == com.example.OMS_1.enums.Role.MANAGER) {
            if (inventory.getProduct().getManager() == null || !inventory.getProduct().getManager().getId().equals(loggedInUser.getId())) {
                throw new RuntimeException("You are not authorized to access/modify inventory for this product");
            }
        }
    }

    public InventoryResponseDTO addStock(InventoryRequestDTO request) {
        InventoryEntity inventory = inventoryRepository.findByProduct_Id(request.getProductId())
                .orElseThrow(
                        () -> new RuntimeException("Inventory not found for product id: " + request.getProductId()));

        validateManagerAccess(inventory);

        if (request.getQuantity() <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        inventory.setAvailableQuantity(inventory.getAvailableQuantity() + request.getQuantity());

        InventoryEntity updatedInventory = inventoryRepository.save(inventory);

        com.example.OMS_1.Entity.InventoryLogEntity log = com.example.OMS_1.Entity.InventoryLogEntity.builder()
                .productId(updatedInventory.getProduct().getId())
                .productName(updatedInventory.getProduct().getName())
                .type("RESTOCK")
                .quantity(request.getQuantity())
                .resultingQuantity(updatedInventory.getAvailableQuantity())
                .reference("Manual stock adjustment by operator")
                .build();
        inventoryLogRepository.save(log);

        InventoryResponseDTO response = InventoryResponseDTO.builder()
                .productId(updatedInventory.getProduct().getId())
                .productName(updatedInventory.getProduct().getName())
                .availableQuantity(updatedInventory.getAvailableQuantity())
                .reservedQuantity(updatedInventory.getReservedQuantity())
                .build();

        return response;
    }

    public InventoryResponseDTO reduceStock(InventoryRequestDTO request) {
        InventoryEntity inventory = inventoryRepository.findByProduct_Id(request.getProductId())
                .orElseThrow(
                        () -> new RuntimeException("Inventory not found for product id :" + request.getProductId()));

        validateManagerAccess(inventory);

        if (request.getQuantity() <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        if (inventory.getAvailableQuantity() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock for product id: " + request.getProductId());
        }

        inventory.setAvailableQuantity(inventory.getAvailableQuantity() - request.getQuantity());

        InventoryEntity saved = inventoryRepository.save(inventory);

        com.example.OMS_1.Entity.InventoryLogEntity log = com.example.OMS_1.Entity.InventoryLogEntity.builder()
                .productId(saved.getProduct().getId())
                .productName(saved.getProduct().getName())
                .type("REDUCTION")
                .quantity(-request.getQuantity())
                .resultingQuantity(saved.getAvailableQuantity())
                .reference("Manual stock adjustment by operator")
                .build();
        inventoryLogRepository.save(log);

        InventoryResponseDTO response = InventoryResponseDTO.builder()
                .productId(saved.getProduct().getId())
                .productName(saved.getProduct().getName())
                .availableQuantity(saved.getAvailableQuantity())
                .reservedQuantity(saved.getReservedQuantity())
                .build();

        return response;
    }

    public boolean isStockAvailable(InventoryRequestDTO request) {
        InventoryEntity inventory = inventoryRepository.findByProduct_Id(request.getProductId())
                .orElseThrow(
                        () -> new RuntimeException("Inventory not found for product id: " + request.getProductId()));

        return inventory.getAvailableQuantity() >= request.getQuantity();
    }

    public List<InventoryResponseDTO> getAllInventory() {
        List<InventoryEntity> inventories = inventoryRepository.findAll();

        UserEntity loggedInUser = getLoggedInUser();
        if (loggedInUser != null && loggedInUser.getRole() == com.example.OMS_1.enums.Role.MANAGER) {
            final UUID managerId = loggedInUser.getId();
            inventories = inventories.stream()
                    .filter(i -> i.getProduct() != null && i.getProduct().getManager() != null && i.getProduct().getManager().getId().equals(managerId))
                    .toList();
        }

        return inventories.stream().map(inventory -> InventoryResponseDTO.builder()
                .productId(inventory.getProduct().getId())
                .productName(inventory.getProduct().getName())
                .availableQuantity(inventory.getAvailableQuantity())
                .reservedQuantity(inventory.getReservedQuantity())
                .reorderLevel(inventory.getReorderLevel())
                .build()).toList();
    }

    public InventoryResponseDTO updateStock(InventoryRequestDTO request) {
        InventoryEntity inventory = inventoryRepository.findByProduct_Id(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Inventory not found for product id: " + request.getProductId()));

        validateManagerAccess(inventory);

        Integer oldQty = inventory.getAvailableQuantity();

        if (request.getQuantity() != null) {
            if (request.getQuantity() < 0) {
                throw new RuntimeException("Quantity cannot be negative");
            }
            inventory.setAvailableQuantity(request.getQuantity());
        }

        if (request.getReorderLevel() != null) {
            if (request.getReorderLevel() < 0) {
                throw new RuntimeException("Reorder level cannot be negative");
            }
            inventory.setReorderLevel(request.getReorderLevel());
        }

        InventoryEntity saved = inventoryRepository.save(inventory);

        Integer newQty = saved.getAvailableQuantity();
        if (!oldQty.equals(newQty)) {
            int diff = newQty - oldQty;
            String type = diff > 0 ? "RESTOCK" : "REDUCTION";
            com.example.OMS_1.Entity.InventoryLogEntity log = com.example.OMS_1.Entity.InventoryLogEntity.builder()
                    .productId(saved.getProduct().getId())
                    .productName(saved.getProduct().getName())
                    .type(type)
                    .quantity(diff)
                    .resultingQuantity(newQty)
                    .reference("Manual stock update")
                    .build();
            inventoryLogRepository.save(log);
        }

        return InventoryResponseDTO.builder()
                .productId(saved.getProduct().getId())
                .productName(saved.getProduct().getName())
                .availableQuantity(saved.getAvailableQuantity())
                .reservedQuantity(saved.getReservedQuantity())
                .reorderLevel(saved.getReorderLevel())
                .build();
    }

    public List<StockTransactionDTO> getHistory(UUID productId) {
        InventoryEntity inventory = inventoryRepository.findByProduct_Id(productId)
                .orElseThrow(() -> new RuntimeException("Inventory not found for product id: " + productId));

        validateManagerAccess(inventory);

        List<com.example.OMS_1.Entity.InventoryLogEntity> logs = inventoryLogRepository.findByProductIdOrderByTimestampDesc(productId);
        return logs.stream().map(log -> StockTransactionDTO.builder()
                .transactionId(log.getId().toString().substring(0, 8))
                .productId(log.getProductId())
                .productName(log.getProductName())
                .type(log.getType())
                .quantity(log.getQuantity())
                .resultingQuantity(log.getResultingQuantity())
                .timestamp(log.getTimestamp())
                .reference(log.getReference())
                .build()).toList();
    }
}