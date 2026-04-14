package com.fooddelivery.notification.listener;

import com.fooddelivery.common.event.OrderEvent;
import com.fooddelivery.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = "order-queue")
    public void handleOrderEvent(OrderEvent event) {
        log.info("Received order event: {}", event.getEventType());

        switch (event.getEventType()) {
            case "ORDER_PLACED":
                notificationService.sendPushNotification(
                        event.getUserId(),
                        "Order Placed",
                        "Your order " + event.getOrderNumber() + " has been placed successfully!"
                );
                break;

            case "ORDER_STATUS_UPDATED":
                notificationService.sendPushNotification(
                        event.getUserId(),
                        "Order Update",
                        "Your order " + event.getOrderNumber() + " is now " + event.getStatus()
                );
                break;

            default:
                log.info("Unhandled order event type: {}", event.getEventType());
        }
    }
}
