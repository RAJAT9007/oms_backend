package com.example.OMS_1.Service;

import com.example.OMS_1.DTO.DashboardStatsDTO;
import com.example.OMS_1.DTO.OrderItemResponseDTO;
import com.example.OMS_1.DTO.OrderResponseDTO;
import com.example.OMS_1.DTO.UserResponseDTO;
import com.example.OMS_1.DTO.ShippingAddressResponseDTO;
import com.example.OMS_1.DTO.ProductResponseDTO;
import com.example.OMS_1.Entity.OrderEntity;
import com.example.OMS_1.Repository.CategoryRepository;
import com.example.OMS_1.Repository.InventoryRepository;
import com.example.OMS_1.Repository.OrderRepository;
import com.example.OMS_1.Repository.ProductRepository;
import com.example.OMS_1.Repository.UserRepository;
import com.example.OMS_1.enums.OrderStatus;
import com.example.OMS_1.enums.Role;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final InventoryRepository inventoryRepository;

    public DashboardService(ProductRepository productRepository,
                            CategoryRepository categoryRepository,
                            OrderRepository orderRepository,
                            UserRepository userRepository,
                            InventoryRepository inventoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.inventoryRepository = inventoryRepository;
    }

    public DashboardStatsDTO getStats() {
        long totalProducts = productRepository.count();
        long totalCategories = categoryRepository.count();
        
        long totalOrders = orderRepository.count();
        
        long totalCustomers = userRepository.countByRole(Role.CUSTOMER);
        long totalManagers = userRepository.countByRole(Role.MANAGER);
        
        BigDecimal totalRevenue = orderRepository.sumTotalAmountByOrderStatusNotCancelled();
                
        long pendingOrdersCount = orderRepository.countOrdersByStatus().stream()
                .filter(row -> row[0] == OrderStatus.PENDING)
                .map(row -> (Long) row[1])
                .findFirst()
                .orElse(0L);
                
        long lowStockCount = inventoryRepository.countLowStockItems();
                
        List<OrderResponseDTO> recentOrders = orderRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(this::mapToOrderResponseDTO)
                .toList();

        // 6 months revenue history (fetching only essential fields from database to avoid full entity graphs)
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM yyyy");
        Map<String, BigDecimal> revMap = new HashMap<>();
        Map<String, Long> countMap = new HashMap<>();
        
        List<Object[]> rawPoints = orderRepository.findRevenueDataPoints();
        for (Object[] row : rawPoints) {
            LocalDateTime createdAt = (LocalDateTime) row[0];
            BigDecimal totalAmount = (BigDecimal) row[1];
            String label = createdAt.format(formatter);
            revMap.put(label, revMap.getOrDefault(label, BigDecimal.ZERO).add(totalAmount));
            countMap.put(label, countMap.getOrDefault(label, 0L) + 1);
        }
        
        List<DashboardStatsDTO.RevenueDataPoint> revenueHistory = new ArrayList<>();
        LocalDateTime current = LocalDateTime.now();
        for (int i = 5; i >= 0; i--) {
            String label = current.minusMonths(i).format(formatter);
            BigDecimal revenue = revMap.getOrDefault(label, BigDecimal.ZERO);
            long count = countMap.getOrDefault(label, 0L);
            revenueHistory.add(DashboardStatsDTO.RevenueDataPoint.builder()
                    .label(label)
                    .revenue(revenue)
                    .ordersCount(count)
                    .build());
        }

        // Order Status counts
        List<Object[]> statusCounts = orderRepository.countOrdersByStatus();
        Map<String, Long> orderStatusCounts = new HashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            orderStatusCounts.put(status.name(), 0L);
        }
        for (Object[] row : statusCounts) {
            OrderStatus status = (OrderStatus) row[0];
            Long count = (Long) row[1];
            orderStatusCounts.put(status.name(), count);
        }

        return DashboardStatsDTO.builder()
                .totalProducts(totalProducts)
                .totalCategories(totalCategories)
                .totalOrders(totalOrders)
                .totalCustomers(totalCustomers)
                .totalManagers(totalManagers)
                .totalRevenue(totalRevenue)
                .pendingOrdersCount(pendingOrdersCount)
                .lowStockCount(lowStockCount)
                .recentOrders(recentOrders)
                .revenueHistory(revenueHistory)
                .orderStatusCounts(orderStatusCounts)
                .build();
    }

    private OrderResponseDTO mapToOrderResponseDTO(OrderEntity order) {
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
}
