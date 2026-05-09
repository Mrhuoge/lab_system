package com.czy.lab_system.repository;

import com.czy.lab_system.entity.Experiment;
import com.czy.lab_system.entity.ExperimentBooking;
import com.czy.lab_system.entity.ExperimentBookingStatus;
import com.czy.lab_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ExperimentBookingRepository extends JpaRepository<ExperimentBooking, Long> {
    List<ExperimentBooking> findByUserOrderByCreatedAtDesc(User user);

    List<ExperimentBooking> findAllByOrderByCreatedAtDesc();

    List<ExperimentBooking> findByExperimentAndStartTimeBetweenOrderByStartTimeAsc(
            Experiment experiment,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    List<ExperimentBooking> findByBookingStatus(ExperimentBookingStatus bookingStatus);
}
