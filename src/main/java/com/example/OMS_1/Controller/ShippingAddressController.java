package com.example.OMS_1.Controller;

import com.example.OMS_1.DTO.ShippingAddressRequestDTO;
import com.example.OMS_1.DTO.ShippingAddressResponseDTO;
import com.example.OMS_1.Service.ShippingAddressService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/shipping-addresses")
public class ShippingAddressController {

    private final ShippingAddressService shippingAddressService;

    public ShippingAddressController(ShippingAddressService shippingAddressService){
        this.shippingAddressService = shippingAddressService;
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ShippingAddressResponseDTO> createAddress(@RequestBody ShippingAddressRequestDTO requestDTO) {
        ShippingAddressResponseDTO response = shippingAddressService.createShippingAddress(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/update/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ShippingAddressResponseDTO> updateAddress(@PathVariable UUID id, @RequestBody ShippingAddressRequestDTO requestDTO){
        ShippingAddressResponseDTO responseDTO = shippingAddressService.updateAddress(id, requestDTO);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<java.util.List<ShippingAddressResponseDTO>> getAddressesByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(shippingAddressService.getAddressesByUserId(userId));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> deleteAddress(@PathVariable UUID id) {
        shippingAddressService.deleteAddress(id);
        return ResponseEntity.ok().build();
    }
}
