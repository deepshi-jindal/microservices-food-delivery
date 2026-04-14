package com.fooddelivery.user.repository;

import com.fooddelivery.user.entity.DeliveryDriver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryDriverRepository extends JpaRepository<DeliveryDriver, Long> {
    Optional<DeliveryDriver> findByUserId(Long userId);

    @Query("SELECT d FROM DeliveryDriver d WHERE d.availabilityStatus = 'ONLINE'")
    List<DeliveryDriver> findAvailableDrivers();
}
