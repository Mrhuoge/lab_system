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
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class ExperimentBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Booking number must not be blank")
    @Size(max = 50, message = "Booking number must be at most 50 characters")
    @Column(nullable = false, unique = true, length = 50)
    private String bookingNo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "experiment_id", nullable = false)
    @NotNull(message = "Experiment must not be null")
    private Experiment experiment;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User must not be null")
    private User user;

    @NotBlank(message = "Experiment snapshot name must not be blank")
    @Size(max = 100, message = "Experiment snapshot name must be at most 100 characters")
    @Column(nullable = false, length = 100)
    private String experimentName;

    @Size(max = 500, message = "Experiment snapshot description must be at most 500 characters")
    @Column(length = 500)
    private String experimentDescription;

    @NotNull(message = "Experiment count must not be null")
    @Min(value = 1, message = "Experiment count must be at least 1")
    @Column(nullable = false)
    private Integer experimentCount;

    @NotNull(message = "Participant count must not be null")
    @Min(value = 1, message = "Participant count must be at least 1")
    @Column(nullable = false)
    private Integer participantCount;

    @NotNull(message = "Start time must not be null")
    @Column(nullable = false)
    private LocalDateTime startTime;

    @NotNull(message = "End time must not be null")
    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private boolean approvalRequired;

    @NotNull(message = "Approval status must not be null")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExperimentApprovalStatus approvalStatus;

    @NotNull(message = "Booking status must not be null")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExperimentBookingStatus bookingStatus;

    @Size(max = 500, message = "Remark must be at most 500 characters")
    @Column(length = 500)
    private String remark;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
