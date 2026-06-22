package com.example.OMS_1.Service;

import com.example.OMS_1.DTO.ShippingAddressRequestDTO;
import com.example.OMS_1.DTO.ShippingAddressResponseDTO;
import com.example.OMS_1.DTO.UserResponseDTO;
import com.example.OMS_1.Entity.OrderEntity;
import com.example.OMS_1.Entity.ShippingAddressesEntity;
import com.example.OMS_1.Entity.UserEntity;
import com.example.OMS_1.Repository.OrderRepository;
import com.example.OMS_1.Repository.ShippingAddressRepository;
import com.example.OMS_1.Repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ShippingAddressService {

    private ShippingAddressRepository shippingAddressRepository;
    private UserRepository userRepository;
    private OrderRepository orderRepository;

    public ShippingAddressService(ShippingAddressRepository shippingAddressRepository,
                                  UserRepository userRepository,
                                  OrderRepository orderRepository) {
        this.shippingAddressRepository = shippingAddressRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    private UserEntity getLoggedInUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User is not authenticated");
        }
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Logged in user not found"));
    }

    public ShippingAddressResponseDTO createShippingAddress(ShippingAddressRequestDTO requestDTO){
        UserEntity user = getLoggedInUser();
        if (user.getRole() == com.example.OMS_1.enums.Role.ADMIN || user.getRole() == com.example.OMS_1.enums.Role.MANAGER) {
            if (requestDTO.getUserId() != null) {
                user = userRepository.findById(requestDTO.getUserId())
                        .orElseThrow(() -> new RuntimeException("User not found with id: " + requestDTO.getUserId()));
            }
        } else {
            requestDTO.setUserId(user.getId());
        }

        ShippingAddressesEntity address = ShippingAddressesEntity.builder()
                .userId(user)
                .fullAddress(requestDTO.getFullAddress())
                .city(requestDTO.getCity())
                .state(requestDTO.getState())
                .postalCode(requestDTO.getPostalCode())
                .country(requestDTO.getCountry())
                .build();

        ShippingAddressesEntity saved = shippingAddressRepository.save(address);

        ShippingAddressResponseDTO response = ShippingAddressResponseDTO.builder()
                .id(saved.getId())
                .userId(saved.getUserId().getId())
                .fullAddress(saved.getFullAddress())
                .city(saved.getCity())
                .state(saved.getState())
                .postalCode(saved.getPostalCode())
                .country(saved.getCountry())
                .build();

        return response;
    }

    @Transactional
    public ShippingAddressResponseDTO updateAddress (UUID addressId, ShippingAddressRequestDTO requestDTO){

        ShippingAddressesEntity address = shippingAddressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Shipping address not found with id: " + addressId));

        UserEntity loggedInUser = getLoggedInUser();
        if (loggedInUser.getRole() == com.example.OMS_1.enums.Role.CUSTOMER && !address.getUserId().getId().equals(loggedInUser.getId())) {
            throw new RuntimeException("You are not authorized to update this shipping address");
        }

        if(requestDTO.getUserId() != null && (loggedInUser.getRole() == com.example.OMS_1.enums.Role.ADMIN || loggedInUser.getRole() == com.example.OMS_1.enums.Role.MANAGER)){
            UserEntity user = userRepository.findById(requestDTO.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + requestDTO.getUserId()));
            address.setUserId(user);
        }
        if(requestDTO.getFullAddress() != null){
            address.setFullAddress(requestDTO.getFullAddress());
        }
        if(requestDTO.getCity() != null){
            address.setCity(requestDTO.getCity());
        }
        if(requestDTO.getState() != null){
            address.setState(requestDTO.getState());
        }
        if(requestDTO.getPostalCode() != null){
            address.setPostalCode(requestDTO.getPostalCode());
        }
        if(requestDTO.getCountry() != null){
            address.setCountry(requestDTO.getCountry());
        }
        ShippingAddressesEntity updated = shippingAddressRepository.save(address);

        ShippingAddressResponseDTO response = ShippingAddressResponseDTO.builder()
                .id(updated.getId())
                .userId(updated.getUserId().getId())
                .fullAddress(updated.getFullAddress())
                .city(updated.getCity())
                .state(updated.getState())
                .postalCode(updated.getPostalCode())
                .country(updated.getCountry())
                .build();

        return response;
    }

    public java.util.List<ShippingAddressResponseDTO> getAddressesByUserId(UUID userId) {
        UserEntity loggedInUser = getLoggedInUser();
        if (loggedInUser.getRole() == com.example.OMS_1.enums.Role.CUSTOMER && !loggedInUser.getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to view these shipping addresses");
        }

        return shippingAddressRepository.findByUserId_Id(userId).stream()
                .map(address -> ShippingAddressResponseDTO.builder()
                        .id(address.getId())
                        .userId(address.getUserId().getId())
                        .fullAddress(address.getFullAddress())
                        .city(address.getCity())
                        .state(address.getState())
                        .postalCode(address.getPostalCode())
                        .country(address.getCountry())
                        .build())
                .toList();
    }

    @Transactional
    public void deleteAddress(UUID id) {
        ShippingAddressesEntity address = shippingAddressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Shipping address not found with id: " + id));

        UserEntity loggedInUser = getLoggedInUser();
        if (loggedInUser.getRole() == com.example.OMS_1.enums.Role.CUSTOMER && !address.getUserId().getId().equals(loggedInUser.getId())) {
            throw new RuntimeException("You are not authorized to delete this shipping address");
        }

        // Detach this address from all orders that reference it before deleting.
        // This prevents the FK constraint violation from PostgreSQL.
        // Historical orders will simply show no shipping address.
        List<OrderEntity> referencingOrders = orderRepository.findByShippingAddress_Id(id);
        for (OrderEntity order : referencingOrders) {
            order.setShippingAddress(null);
        }
        orderRepository.saveAll(referencingOrders);

        shippingAddressRepository.delete(address);
    }
}
