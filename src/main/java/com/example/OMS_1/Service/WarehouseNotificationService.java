package com.example.OMS_1.Service;

import com.example.OMS_1.Entity.OrderEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class WarehouseNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(WarehouseNotificationService.class);

    @Async
    public void sendOrderToWarehouse(OrderEntity order) {
        if (order == null) {
            logger.warn("[Warehouse Service - ASYNC] WARNING: Order is null, cannot send to warehouse");
            return;
        }

        logger.info("[Warehouse Service - ASYNC] Initiating asynchronous order transfer to warehouse for Order ID: {}...", order.getId());
        try {
            // Simulate processing / network latency
            Thread.sleep(4000);
            int itemCount = (order.getItems() != null) ? order.getItems().size() : 0;
            logger.info("[Warehouse Service - ASYNC] SUCCESS: Notification received by Warehouse. Order ID {} is queued for packing. Total Items: {}", 
                order.getId(), 
                itemCount);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("[Warehouse Service - ASYNC] ERROR: Notification interrupted for Order ID: {}", order.getId(), e);
        } catch (Exception e) {
            logger.error("[Warehouse Service - ASYNC] ERROR: Unexpected error while processing Order ID: {}", order.getId(), e);
        }
    }
}
