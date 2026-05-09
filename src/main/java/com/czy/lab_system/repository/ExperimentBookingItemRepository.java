package com.czy.lab_system.repository;

import com.czy.lab_system.entity.ExperimentBooking;
import com.czy.lab_system.entity.ExperimentBookingItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExperimentBookingItemRepository extends JpaRepository<ExperimentBookingItem, Long> {
    List<ExperimentBookingItem> findByBooking(ExperimentBooking booking);
}
