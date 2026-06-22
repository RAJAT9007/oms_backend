package com.example.OMS_1.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatsDTO {
    private long totalProducts;
    private long totalCategories;
    private long totalOrders;
    private long totalCustomers;
    private long totalManagers;
    private BigDecimal totalRevenue;
    private long pendingOrdersCount;
    private long lowStockCount;
    private List<OrderResponseDTO> recentOrders;
    private List<RevenueDataPoint> revenueHistory;
    private Map<String, Long> orderStatusCounts;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class RevenueDataPoint {
        private String label;
        private BigDecimal revenue;
        private long ordersCount;
    }
}
