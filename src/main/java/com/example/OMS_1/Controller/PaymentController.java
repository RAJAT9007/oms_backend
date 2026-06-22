package com.example.OMS_1.Controller;

import com.example.OMS_1.DTO.PaymentOrderRequestDTO;
import com.example.OMS_1.DTO.PaymentOrderResponseDTO;
import com.example.OMS_1.DTO.PaymentVerifyRequestDTO;
import com.example.OMS_1.Service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create-order")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentOrderResponseDTO> createOrder(
            @RequestHeader(value = "Origin", required = false) String origin,
            @RequestBody PaymentOrderRequestDTO request) {
        PaymentOrderResponseDTO response = paymentService.createPaymentOrder(request.getOrderId(), origin);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> verifyPayment(@RequestBody PaymentVerifyRequestDTO verifyRequest) {
        boolean isSuccess = paymentService.verifyPayment(verifyRequest);
        if (isSuccess) {
            return ResponseEntity.ok(Map.of("status", "SUCCESS", "message", "Payment verified successfully"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("status", "FAILED", "message", "Payment verification failed"));
        }
    }
}
