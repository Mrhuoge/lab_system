package com.czy.lab_system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ExperimentBookingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    @NotNull(message = "Booking must not be null")
    private ExperimentBooking booking;

    @ManyToOne(optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    @NotNull(message = "Device must not be null")
    private Device device;

    @NotNull(message = "Required per set must not be null")
    @Min(value = 1, message = "Required per set must be at least 1")
    @Column(nullable = false)
    private Integer requiredPerSet;

    @NotNull(message = "Experiment count must not be null")
    @Min(value = 1, message = "Experiment count must be at least 1")
    @Column(nullable = false)
    private Integer experimentCount;

    @NotNull(message = "Required total must not be null")
    @Min(value = 1, message = "Required total must be at least 1")
    @Column(nullable = false)
    private Integer requiredTotal;
}
