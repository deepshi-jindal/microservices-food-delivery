package com.fooddelivery.payment.service;

import com.fooddelivery.common.event.PaymentEvent;
import com.fooddelivery.common.exception.BadRequestException;
import com.fooddelivery.common.exception.ResourceNotFoundException;
import com.fooddelivery.payment.dto.PaymentRequest;
import com.fooddelivery.payment.entity.Payment;
import com.fooddelivery.payment.entity.Wallet;
import com.fooddelivery.payment.repository.PaymentRepository;
import com.fooddelivery.payment.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final WalletRepository walletRepository;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public Payment initiatePayment(PaymentRequest request) {
        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .userId(request.getUserId())
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .status("PENDING")
                .build();

        return paymentRepository.save(payment);
    }

    @Transactional
    public Payment processPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if ("COMPLETED".equals(payment.getStatus())) {
            throw new BadRequestException("Payment already completed");
        }

        // Simulate payment processing
        String transactionId = "TXN-" + UUID.randomUUID().toString();
        payment.setTransactionId(transactionId);
        payment.setStatus("COMPLETED");
        payment.setGatewayResponse("Payment successful");

        payment = paymentRepository.save(payment);

        // Publish payment event
        publishPaymentEvent(payment, "PAYMENT_COMPLETED");

        return payment;
    }

    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order"));
    }

    @Transactional
    public Wallet getOrCreateWallet(Long userId) {
        return walletRepository.findByUserId(userId)
                .orElseGet(() -> walletRepository.save(
                        Wallet.builder().userId(userId).balance(BigDecimal.ZERO).build()
                ));
    }

    @Transactional
    public Wallet addMoneyToWallet(Long userId, BigDecimal amount) {
        Wallet wallet = getOrCreateWallet(userId);
        wallet.setBalance(wallet.getBalance().add(amount));
        return walletRepository.save(wallet);
    }

    private void publishPaymentEvent(Payment payment, String eventType) {
        PaymentEvent event = PaymentEvent.builder()
                .paymentId(payment.getId())
                .orderId(payment.getOrderId())
                .userId(payment.getUserId())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .eventType(eventType)
                .timestamp(LocalDateTime.now())
                .build();

        rabbitTemplate.convertAndSend("payment-exchange", "payment.events", event);
    }
}
