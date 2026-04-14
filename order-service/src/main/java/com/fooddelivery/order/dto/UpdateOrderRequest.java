package com.fooddelivery.order.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class UpdateOrderRequest {
    private String status;
    private String paymentStatus;
    private BigDecimal subtotal;
    private BigDecimal deliveryFee;
    private BigDecimal tax;
    private BigDecimal totalAmount;
    private String specialInstructions;
}
