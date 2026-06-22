package com.example.OMS_1.Controller;

import com.example.OMS_1.DTO.InventoryRequestDTO;
import com.example.OMS_1.DTO.InventoryResponseDTO;
import com.example.OMS_1.DTO.StockTransactionDTO;
import com.example.OMS_1.Service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
public class InventoryController {

    private InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/addStock")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<InventoryResponseDTO> addStock(@RequestBody InventoryRequestDTO requestDTO) {
        InventoryResponseDTO response = inventoryService.addStock(requestDTO);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/checkStock")
    public boolean checkStock(@RequestBody InventoryRequestDTO request) {
        return inventoryService.isStockAvailable(request);
    }

    @PostMapping("/reduceStock")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<InventoryResponseDTO> reduceStock(@RequestBody InventoryRequestDTO request) {
        InventoryResponseDTO response = inventoryService.reduceStock(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    public ResponseEntity<java.util.List<InventoryResponseDTO>> getAllInventory() {
        return ResponseEntity.ok(inventoryService.getAllInventory());
    }

    @PostMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<InventoryResponseDTO> updateStock(@RequestBody InventoryRequestDTO requestDTO) {
        InventoryResponseDTO response = inventoryService.updateStock(requestDTO);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history/{productId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<StockTransactionDTO>> getInventoryHistory(@PathVariable UUID productId) {
        List<StockTransactionDTO> response = inventoryService.getHistory(productId);
        return ResponseEntity.ok(response);
    }
}