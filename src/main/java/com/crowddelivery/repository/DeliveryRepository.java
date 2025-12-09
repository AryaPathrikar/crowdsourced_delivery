package com.crowddelivery.repository;

import com.crowddelivery.entity.Delivery;
import com.crowddelivery.entity.enums.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Delivery entity operations.
 */
@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findByStatus(DeliveryStatus status);
    List<Delivery> findByCustomerId(Long customerId);
    List<Delivery> findByCommuterId(Long commuterId);
    long countByStatus(DeliveryStatus status);
}

