package com.fooddelivery.restaurant.controller;

import com.fooddelivery.common.dto.ApiResponse;
import com.fooddelivery.restaurant.entity.MenuItem;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.restaurant.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    @PostMapping
    public ResponseEntity<ApiResponse<Restaurant>> createRestaurant(@RequestBody Restaurant restaurant) {
        Restaurant created = restaurantService.createRestaurant(restaurant);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Restaurant created successfully", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Restaurant>>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(ApiResponse.success(restaurants));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Restaurant>> getRestaurantById(@PathVariable Long id) {
        Restaurant restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(ApiResponse.success(restaurant));
    }

    @GetMapping("/nearby")
    public ResponseEntity<ApiResponse<List<Restaurant>>> getNearbyRestaurants(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude,
            @RequestParam(defaultValue = "5.0") Double radius) {
        List<Restaurant> restaurants = restaurantService.getNearbyRestaurants(latitude, longitude, radius);
        return ResponseEntity.ok(ApiResponse.success(restaurants));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Restaurant>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        Restaurant restaurant = restaurantService.updateRestaurantStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Status updated successfully", restaurant));
    }

    @GetMapping("/{id}/menu")
    public ResponseEntity<ApiResponse<List<MenuItem>>> getMenu(@PathVariable Long id) {
        List<MenuItem> menu = restaurantService.getRestaurantMenu(id);
        return ResponseEntity.ok(ApiResponse.success(menu));
    }

    @PostMapping("/{id}/menu-items")
    public ResponseEntity<ApiResponse<MenuItem>> addMenuItem(
            @PathVariable Long id,
            @RequestBody MenuItem menuItem) {
        MenuItem created = restaurantService.addMenuItem(id, menuItem);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Menu item added successfully", created));
    }

    @PutMapping("/menu-items/{itemId}")
    public ResponseEntity<ApiResponse<MenuItem>> updateMenuItem(
            @PathVariable Long itemId,
            @RequestBody MenuItem menuItem) {
        MenuItem updated = restaurantService.updateMenuItem(itemId, menuItem);
        return ResponseEntity.ok(ApiResponse.success("Menu item updated successfully", updated));
    }
}
