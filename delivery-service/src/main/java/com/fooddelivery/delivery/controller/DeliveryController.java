package com.fooddelivery.delivery.controller;

import com.fooddelivery.common.dto.ApiResponse;
import com.fooddelivery.delivery.dto.CreateDeliveryRequest;
import com.fooddelivery.delivery.entity.Delivery;
import com.fooddelivery.delivery.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping
    public ResponseEntity<ApiResponse<Delivery>> createDelivery(@RequestBody CreateDeliveryRequest request) {
        Delivery delivery = deliveryService.createDelivery(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Delivery created successfully", delivery));
    }

    @PostMapping("/{deliveryId}/assign")
    public ResponseEntity<ApiResponse<Delivery>> assignDriver(
            @PathVariable Long deliveryId,
            @RequestParam Long driverId) {
        Delivery delivery = deliveryService.assignDriver(deliveryId, driverId);
        return ResponseEntity.ok(ApiResponse.success("Driver assigned successfully", delivery));
    }

    @PutMapping("/{deliveryId}/status")
    public ResponseEntity<ApiResponse<Delivery>> updateStatus(
            @PathVariable Long deliveryId,
            @RequestParam String status) {
        Delivery delivery = deliveryService.updateStatus(deliveryId, status);
        return ResponseEntity.ok(ApiResponse.success("Delivery status updated", delivery));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<Delivery>> getDeliveryByOrderId(@PathVariable Long orderId) {
        Delivery delivery = deliveryService.getDeliveryByOrderId(orderId);
        return ResponseEntity.ok(ApiResponse.success(delivery));
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<ApiResponse<List<Delivery>>> getDriverDeliveries(@PathVariable Long driverId) {
        List<Delivery> deliveries = deliveryService.getDriverDeliveries(driverId);
        return ResponseEntity.ok(ApiResponse.success(deliveries));
    }
}
