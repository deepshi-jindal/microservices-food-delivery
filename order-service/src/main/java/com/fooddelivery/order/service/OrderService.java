package com.fooddelivery.order.service;

import com.fooddelivery.common.event.OrderEvent;
import com.fooddelivery.common.exception.BadRequestException;
import com.fooddelivery.common.exception.ResourceNotFoundException;
import com.fooddelivery.order.dto.AddToCartRequest;
import com.fooddelivery.order.dto.CreateOrderRequest;
import com.fooddelivery.order.dto.UpdateOrderRequest;
import com.fooddelivery.order.entity.*;
import com.fooddelivery.order.repository.CartRepository;
import com.fooddelivery.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public Cart addToCart(AddToCartRequest request) {
        Cart cart = cartRepository.findByUserIdAndRestaurantId(
                        request.getUserId(), request.getRestaurantId())
                .orElseGet(() -> Cart.builder()
                        .userId(request.getUserId())
                        .restaurantId(request.getRestaurantId())
                        .build());

        CartItem cartItem = CartItem.builder()
                .cart(cart)
                .menuItemId(request.getMenuItemId())
                .itemName(request.getItemName())
                .quantity(request.getQuantity())
                .price(request.getPrice())
                .build();

        cart.getItems().add(cartItem);
        return cartRepository.save(cart);
    }

    public Cart getCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        Cart cart = cartRepository.findByUserIdAndRestaurantId(
                        request.getUserId(), request.getRestaurantId())
                .orElseThrow(() -> new BadRequestException("Cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        // Calculate totals
        BigDecimal subtotal = cart.getItems().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal deliveryFee = new BigDecimal("50.00");
        BigDecimal tax = subtotal.multiply(new BigDecimal("0.05")); // 5% tax
        BigDecimal totalAmount = subtotal.add(deliveryFee).add(tax);

        // Create order
        Order order = Order.builder()
                .orderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .userId(request.getUserId())
                .restaurantId(request.getRestaurantId())
                .deliveryAddressId(request.getDeliveryAddressId())
                .subtotal(subtotal)
                .deliveryFee(deliveryFee)
                .tax(tax)
                .totalAmount(totalAmount)
                .status("PLACED")
                .paymentStatus("PENDING")
                .specialInstructions(request.getSpecialInstructions())
                .estimatedDeliveryTime(LocalDateTime.now().plusMinutes(45))
                .build();

        // Add order items from cart
        final Order finalOrder = order;
        cart.getItems().forEach(cartItem -> {
            OrderItem orderItem = OrderItem.builder()
                    .order(finalOrder)
                    .menuItemId(cartItem.getMenuItemId())
                    .itemName(cartItem.getItemName())
                    .quantity(cartItem.getQuantity())
                    .price(cartItem.getPrice())
                    .build();
            finalOrder.getItems().add(orderItem);
        });

        order = orderRepository.save(order);

        // Clear cart
        cartRepository.delete(cart);

        // Publish order event
        publishOrderEvent(order, "ORDER_PLACED");

        return order;
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, String status) {
        Order order = getOrderById(orderId);
        order.setStatus(status);
        order = orderRepository.save(order);

        publishOrderEvent(order, "ORDER_STATUS_UPDATED");
        return order;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public void deleteOrder(Long orderId) {
        Order order = getOrderById(orderId);
        orderRepository.delete(order);
    }

    @Transactional
    public Order updateOrder(Long orderId, UpdateOrderRequest request) {
        Order order = getOrderById(orderId);

        // Update order status if provided
        if (request.getStatus() != null) {
            order.setStatus(request.getStatus());
        }

        // Update payment status if provided
        if (request.getPaymentStatus() != null) {
            order.setPaymentStatus(request.getPaymentStatus());
        }

        // Update amounts if provided
        if (request.getSubtotal() != null) {
            order.setSubtotal(request.getSubtotal());
        }
        if (request.getDeliveryFee() != null) {
            order.setDeliveryFee(request.getDeliveryFee());
        }
        if (request.getTax() != null) {
            order.setTax(request.getTax());
        }
        if (request.getTotalAmount() != null) {
            order.setTotalAmount(request.getTotalAmount());
        }

        // Update special instructions if provided
        if (request.getSpecialInstructions() != null) {
            order.setSpecialInstructions(request.getSpecialInstructions());
        }

        order = orderRepository.save(order);

        // Publish event
        publishOrderEvent(order, "ORDER_UPDATED");

        return order;
    }

    private void publishOrderEvent(Order order, String eventType) {
        OrderEvent event = OrderEvent.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .restaurantId(order.getRestaurantId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .eventType(eventType)
                .timestamp(LocalDateTime.now())
                .build();

        rabbitTemplate.convertAndSend("order-exchange", "order.events", event);
    }
}
