package com.example.OMS_1.Service;

import com.example.OMS_1.DTO.PaymentOrderResponseDTO;
import com.example.OMS_1.DTO.PaymentVerifyRequestDTO;
import com.example.OMS_1.Entity.OrderEntity;
import com.example.OMS_1.Entity.PaymentEntity;
import com.example.OMS_1.Entity.UserEntity;
import com.example.OMS_1.Repository.OrderRepository;
import com.example.OMS_1.Repository.PaymentRepository;
import com.example.OMS_1.Repository.UserRepository;
import com.example.OMS_1.enums.OrderStatus;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final WarehouseNotificationService warehouseNotificationService;

    @Value("${stripe.key.publishable}")
    private String publishableKey;

    @Value("${stripe.key.secret}")
    private String secretKey;

    @Value("${stripe.mock}")
    private boolean isMockMode;

    @Value("${client.url}")//:https://localhost:4200
    private String clientUrl;

    public PaymentService(OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            UserRepository userRepository,
            WarehouseNotificationService warehouseNotificationService) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.warehouseNotificationService = warehouseNotificationService;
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
    public PaymentOrderResponseDTO createPaymentOrder(UUID orderId, String origin) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));

        UserEntity user = getLoggedInUser();
        // BOLA check: Ensure customer owns the order (or is Admin/Manager)
        if (user.getRole() == com.example.OMS_1.enums.Role.CUSTOMER
                && !order.getCustomer().getId().equals(user.getId())) {
            throw new RuntimeException("You are not authorized to pay for this order");
        }

        if ("PAID".equalsIgnoreCase(order.getPaymentStatus())) {
            throw new RuntimeException("Order is already paid");
        }

        // Amount in cents (1 INR = 100 Cents)
        BigDecimal amountInCents = order.getTotalAmount().multiply(BigDecimal.valueOf(100));

        // Use origin if provided; fallback to default clientUrl
        String currentClientUrl = (origin != null && !origin.isBlank()) ? origin : clientUrl;
        if (currentClientUrl.endsWith("/")) {
            currentClientUrl = currentClientUrl.substring(0, currentClientUrl.length() - 1);
        }

        String sessionId = "mock_session_" + UUID.randomUUID().toString().substring(0, 8);
        // Include order_id in mock URL so frontend receives the same params as real Stripe redirect
        String sessionUrl = currentClientUrl + "/customer/orders?success=true&session_id=" + sessionId + "&order_id=" + orderId;

        if (!isMockMode) {
            try {
                Stripe.apiKey = secretKey;

                SessionCreateParams params = SessionCreateParams.builder()
                        .setMode(SessionCreateParams.Mode.PAYMENT)
                        .setSuccessUrl(currentClientUrl
                                + "/customer/orders?success=true&session_id={CHECKOUT_SESSION_ID}&order_id=" + orderId)
                        .setCancelUrl(currentClientUrl + "/customer/orders?success=false&order_id=" + orderId)
                        .addLineItem(
                                SessionCreateParams.LineItem.builder()
                                        .setQuantity(1L)
                                        .setPriceData(
                                                SessionCreateParams.LineItem.PriceData.builder()
                                                        .setCurrency("usd")
                                                        .setUnitAmount(amountInCents.longValue())
                                                        .setProductData(
                                                                SessionCreateParams.LineItem.PriceData.ProductData
                                                                        .builder()
                                                                        .setName("Order Fulfillment #"
                                                                                + orderId.toString().substring(0, 8)
                                                                                        .toUpperCase())
                                                                        .setDescription("Order Payment")
                                                                        .build())
                                                        .build())
                                        .build())
                        .build();

                Session session = Session.create(params);
                sessionId = session.getId();
                sessionUrl = session.getUrl();
            } catch (StripeException e) {
                throw new RuntimeException("Error creating Stripe checkout session: " + e.getMessage(), e);
            }
        }

        return PaymentOrderResponseDTO.builder()
                .sessionId(sessionId)
                .sessionUrl(sessionUrl)
                .publishableKey(publishableKey)
                .isMock(isMockMode)
                .build();
    }

    @Transactional
    public boolean verifyPayment(PaymentVerifyRequestDTO verifyRequest) {
        OrderEntity order = orderRepository.findById(verifyRequest.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + verifyRequest.getOrderId()));

        UserEntity user = getLoggedInUser();
        // BOLA check
        if (user.getRole() == com.example.OMS_1.enums.Role.CUSTOMER
                && !order.getCustomer().getId().equals(user.getId())) {
            throw new RuntimeException("You are not authorized to verify this order's payment");
        }

        if (!isMockMode) {
            try {
                Stripe.apiKey = secretKey;
                Session session = Session.retrieve(verifyRequest.getSessionId());
                if (!"paid".equals(session.getPaymentStatus())) {
                    throw new RuntimeException(
                            "Payment verification failed: Session is unpaid. Status: " + session.getPaymentStatus());
                }
            } catch (StripeException e) {
                throw new RuntimeException("Error retrieving Stripe session: " + e.getMessage(), e);
            }
        }

        // Session retrieved and verified successfully (or mock success)
        // Update Order Entity
        order.setPaymentStatus("PAID");
        order.setOrderStatus(OrderStatus.PAID);
        OrderEntity savedOrder = orderRepository.save(order);

        // Save Payment record
        PaymentEntity payment = PaymentEntity.builder()
                .orderId(order.getId())
                .userId(order.getCustomer())
                .paymentMethod("Stripe" + (isMockMode ? " (Mock)" : ""))
                .transactionId(verifyRequest.getSessionId())
                .amount(order.getTotalAmount())
                .paymentStatus("PAID")
                .paidAt(LocalDateTime.now())
                .build();
        paymentRepository.save(payment);

        // Force initialization of items collection inside the transactional session thread
        if (savedOrder.getItems() != null) {
            savedOrder.getItems().size();
        }

        // Notify Warehouse Asynchronously
        warehouseNotificationService.sendOrderToWarehouse(savedOrder);

        return true;
    }
}
