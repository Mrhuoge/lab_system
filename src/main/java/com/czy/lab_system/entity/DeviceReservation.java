package com.czy.lab_system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class DeviceReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    @NotNull(message = "Booking must not be null")
    private ExperimentBooking booking;

    @ManyToOne(optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    @NotNull(message = "Device must not be null")
    private Device device;

    @NotNull(message = "Start time must not be null")
    @Column(nullable = false)
    private LocalDateTime startTime;

    @NotNull(message = "End time must not be null")
    @Column(nullable = false)
    private LocalDateTime endTime;

    @NotNull(message = "Reservation status must not be null")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DeviceReservationStatus status;
}
