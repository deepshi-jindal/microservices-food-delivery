package com.fooddelivery.payment.controller;

import com.fooddelivery.common.dto.ApiResponse;
import com.fooddelivery.payment.dto.PaymentRequest;
import com.fooddelivery.payment.entity.Payment;
import com.fooddelivery.payment.entity.Wallet;
import com.fooddelivery.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/payments/initiate")
    public ResponseEntity<ApiResponse<Payment>> initiatePayment(@RequestBody PaymentRequest request) {
        Payment payment = paymentService.initiatePayment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment initiated", payment));
    }

    @PostMapping("/payments/{paymentId}/process")
    public ResponseEntity<ApiResponse<Payment>> processPayment(@PathVariable Long paymentId) {
        Payment payment = paymentService.processPayment(paymentId);
        return ResponseEntity.ok(ApiResponse.success("Payment processed successfully", payment));
    }

    @GetMapping("/payments/order/{orderId}")
    public ResponseEntity<ApiResponse<Payment>> getPaymentByOrderId(@PathVariable Long orderId) {
        Payment payment = paymentService.getPaymentByOrderId(orderId);
        return ResponseEntity.ok(ApiResponse.success(payment));
    }

    @GetMapping("/wallets/{userId}")
    public ResponseEntity<ApiResponse<Wallet>> getWallet(@PathVariable Long userId) {
        Wallet wallet = paymentService.getOrCreateWallet(userId);
        return ResponseEntity.ok(ApiResponse.success(wallet));
    }

    @PostMapping("/wallets/{userId}/add-money")
    public ResponseEntity<ApiResponse<Wallet>> addMoney(
            @PathVariable Long userId,
            @RequestParam BigDecimal amount) {
        Wallet wallet = paymentService.addMoneyToWallet(userId, amount);
        return ResponseEntity.ok(ApiResponse.success("Money added to wallet", wallet));
    }
}
