package com.czy.lab_system.repository;

import com.czy.lab_system.entity.Device;
import com.czy.lab_system.entity.DeviceReservation;
import com.czy.lab_system.entity.DeviceReservationStatus;
import com.czy.lab_system.entity.ExperimentBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface DeviceReservationRepository extends JpaRepository<DeviceReservation, Long> {
    long countByDeviceAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
            Device device,
            Collection<DeviceReservationStatus> statuses,
            LocalDateTime endTime,
            LocalDateTime startTime
    );

    List<DeviceReservation> findByBooking(ExperimentBooking booking);
}
