package com.example.OMS_1.Service;

import com.example.OMS_1.DTO.OrderItemResponseDTO;
import com.example.OMS_1.DTO.OrderRequestDTO;
import com.example.OMS_1.DTO.OrderResponseDTO;
import com.example.OMS_1.DTO.UserResponseDTO;
import com.example.OMS_1.DTO.ShippingAddressResponseDTO;
import com.example.OMS_1.DTO.ProductResponseDTO;
import com.example.OMS_1.Entity.*;
import com.example.OMS_1.Repository.*;
import com.example.OMS_1.enums.OrderStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final ShippingAddressRepository shippingAddressRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final com.example.OMS_1.Repository.InventoryLogRepository inventoryLogRepository;

    public OrderService(OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            UserRepository userRepository,
            ShippingAddressRepository shippingAddressRepository,
            ProductRepository productRepository,
            InventoryRepository inventoryRepository,
            com.example.OMS_1.Repository.InventoryLogRepository inventoryLogRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.userRepository = userRepository;
        this.shippingAddressRepository = shippingAddressRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.inventoryLogRepository = inventoryLogRepository;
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

    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO requestDTO) {
        UserEntity customer = getLoggedInUser();
        if (customer.getRole() == com.example.OMS_1.enums.Role.ADMIN
                || customer.getRole() == com.example.OMS_1.enums.Role.MANAGER) {
            if (requestDTO.getCustomerId() == null) {
                throw new RuntimeException("customerId is required for admin/manager placing an order");
            }
            customer = userRepository.findById(requestDTO.getCustomerId())
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + requestDTO.getCustomerId()));
        } else {
            requestDTO.setCustomerId(customer.getId());
        }

        // Validate request
        if (requestDTO.getShippingAddressId() == null || requestDTO.getItems() == null
                || requestDTO.getItems().isEmpty()) {
            throw new RuntimeException("Invalid order request: shippingAddressId and items are required");
        }

        // Fetch Shipping Address
        ShippingAddressesEntity shippingAddress = shippingAddressRepository.findById(requestDTO.getShippingAddressId())
                .orElseThrow(() -> new RuntimeException(
                        "Shipping address not found with id: " + requestDTO.getShippingAddressId()));

        // Check stock availability for all items first
        for (var item : requestDTO.getItems()) {
            if (item.getProductId() == null || item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new RuntimeException("Invalid item details in request");
            }

            // Check product exists
            var productOpt = productRepository.findById(item.getProductId());
            if (productOpt.isEmpty()) {
                throw new RuntimeException("Product not found with id: " + item.getProductId());
            }

            var inventoryOpt = inventoryRepository.findByProduct_Id(item.getProductId());
            if (inventoryOpt.isEmpty()) {
                throw new RuntimeException("Inventory record not found for product id: " + item.getProductId());
            }

            var inventory = inventoryOpt.get();
            if (inventory.getAvailableQuantity() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product id: " + item.getProductId() + ". Available: "
                        + inventory.getAvailableQuantity() + ", requested: " + item.getQuantity());
            }
        }

        // Compute items total and adjust stock
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItemsEntity> orderItems = new ArrayList<>();

        // Create the base order entity first
        OrderEntity order = OrderEntity.builder()
                .customer(customer)
                .shippingAddress(shippingAddress)
                .orderStatus(OrderStatus.PENDING)
                .paymentStatus("UNPAID")
                .totalAmount(BigDecimal.ZERO) // Temporary, set to actual total below
                .build();

        OrderEntity savedOrder = orderRepository.save(order);

        for (var item : requestDTO.getItems()) {
            // Retrieve inventory and deduct stock
            var inventory = inventoryRepository.findByProduct_Id(item.getProductId()).get();
            inventory.setAvailableQuantity(inventory.getAvailableQuantity() - item.getQuantity());
            inventoryRepository.save(inventory);

            // Fetch product and compute subtotal
            ProductEntity product = productRepository.findById(item.getProductId()).get();
            BigDecimal subTotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(subTotal);

            // Log stock deduction in the transaction table
            com.example.OMS_1.Entity.InventoryLogEntity log = com.example.OMS_1.Entity.InventoryLogEntity.builder()
                    .productId(item.getProductId())
                    .productName(product.getName())
                    .type("SALE")
                    .quantity(-item.getQuantity())
                    .resultingQuantity(inventory.getAvailableQuantity())
                    .reference("Order #" + savedOrder.getId().toString().substring(0, 8).toUpperCase() + " sale deduction")
                    .build();
            inventoryLogRepository.save(log);

            // Build OrderItem
            OrderItemsEntity orderItem = OrderItemsEntity.builder()
                    .order(savedOrder)
                    .product(product)
                    .quantity(item.getQuantity())
                    .price(product.getPrice())
                    .subTotal(subTotal)
                    .build();

            orderItems.add(orderItem);
            orderItemRepository.save(orderItem);
        }

        // Add $20 shipping charge on top of the product subtotal (which already includes GST)
        BigDecimal shippingCharge = BigDecimal.valueOf(20);
        BigDecimal grandTotal = totalAmount.add(shippingCharge);

        // Update the total amount and items in order
        savedOrder.setTotalAmount(grandTotal);
        savedOrder.setItems(orderItems);
        savedOrder = orderRepository.save(savedOrder);

        return mapToResponseDTO(savedOrder);
    }

    public List<OrderResponseDTO> getAllOrders() {
        List<OrderEntity> orders = orderRepository.findAll();
        return orders.stream().map(this::mapToResponseDTO).toList();
    }

    public OrderResponseDTO getOrderById(UUID id) {
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));

        UserEntity loggedInUser = getLoggedInUser();
        if (loggedInUser.getRole() == com.example.OMS_1.enums.Role.CUSTOMER
                && !order.getCustomer().getId().equals(loggedInUser.getId())) {
            throw new RuntimeException("You are not authorized to view this order");
        }

        return mapToResponseDTO(order);
    }

    private OrderResponseDTO mapToResponseDTO(OrderEntity order) {
        List<OrderItemResponseDTO> itemDTOs = order.getItems().stream().map(item -> {
            ProductResponseDTO productDTO = null;
            if (item.getProduct() != null) {
                productDTO = ProductResponseDTO.builder()
                        .id(item.getProduct().getId())
                        .name(item.getProduct().getName())
                        .description(item.getProduct().getDescription())
                        .price(item.getProduct().getPrice())
                        .sku(item.getProduct().getSku())
                        .status(item.getProduct().getStatus())
                        .categoryName(item.getProduct().getCategory() != null ? item.getProduct().getCategory().getName() : "Unassigned")
                        .createdAt(item.getProduct().getCreatedAt())
                        .build();
            }
            return OrderItemResponseDTO.builder()
                    .productName(item.getProduct() != null ? item.getProduct().getName() : "Unknown Product")
                    .quantity(item.getQuantity())
                    .price(item.getPrice())
                    .totalAmount(item.getSubTotal())
                    .subTotal(item.getSubTotal())
                    .product(productDTO)
                    .build();
        }).toList();

        UserResponseDTO customerDTO = null;
        if (order.getCustomer() != null) {
            customerDTO = UserResponseDTO.builder()
                    .id(order.getCustomer().getId())
                    .fullName(order.getCustomer().getFullName())
                    .email(order.getCustomer().getEmail())
                    .phone(order.getCustomer().getPhone())
                    .role(order.getCustomer().getRole().toString())
                    .status(order.getCustomer().getStatus())
                    .build();
        }

        ShippingAddressResponseDTO addressDTO = null;
        if (order.getShippingAddress() != null) {
            addressDTO = ShippingAddressResponseDTO.builder()
                    .id(order.getShippingAddress().getId())
                    .userId(order.getShippingAddress().getUserId().getId())
                    .fullAddress(order.getShippingAddress().getFullAddress())
                    .city(order.getShippingAddress().getCity())
                    .state(order.getShippingAddress().getState())
                    .postalCode(order.getShippingAddress().getPostalCode())
                    .country(order.getShippingAddress().getCountry())
                    .build();
        }

        return OrderResponseDTO.builder()
                .orderId(order.getId())
                .customerName(order.getCustomer().getFullName())
                .totalAmount(order.getTotalAmount())
                .orderStatus(order.getOrderStatus().toString())
                .paymentStatus(order.getPaymentStatus())
                .items(itemDTOs)
                .customer(customerDTO)
                .shippingAddress(addressDTO)
                .createdAt(order.getCreatedAt())
                .build();
    }

    public OrderResponseDTO updateOrder(UUID orderId, OrderStatus newStatus) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));

        if (order.getOrderStatus() == OrderStatus.DELIVERED) {
            throw new RuntimeException("Order cannot be updated");
        }

        // Restore stock if the order is cancelled
        if (newStatus == OrderStatus.CANCELLED && order.getOrderStatus() != OrderStatus.CANCELLED) {
            for (var item : order.getItems()) {
                var inventoryOpt = inventoryRepository.findByProduct_Id(item.getProduct().getId());
                if (inventoryOpt.isPresent()) {
                    var inventory = inventoryOpt.get();
                    inventory.setAvailableQuantity(inventory.getAvailableQuantity() + item.getQuantity());
                    inventoryRepository.save(inventory);

                    // Log stock restoration in the transaction table
                    com.example.OMS_1.Entity.InventoryLogEntity log = com.example.OMS_1.Entity.InventoryLogEntity.builder()
                            .productId(item.getProduct().getId())
                            .productName(item.getProduct().getName())
                            .type("RESTOCK")
                            .quantity(item.getQuantity())
                            .resultingQuantity(inventory.getAvailableQuantity())
                            .reference("Order #" + order.getId().toString().substring(0, 8).toUpperCase() + " cancellation restock")
                            .build();
                    inventoryLogRepository.save(log);
                }
            }
        }

        order.setOrderStatus(newStatus);
        OrderEntity updatedOrder = orderRepository.save(order);

        return mapToResponseDTO(updatedOrder);
    }

    public List<OrderResponseDTO> getLoggedInUserOrders() {
        UserEntity customer = getLoggedInUser();
        List<OrderEntity> orders = orderRepository.findByCustomer_IdOrderByCreatedAtDesc(customer.getId());
        return orders.stream().map(this::mapToResponseDTO).toList();
    }
}