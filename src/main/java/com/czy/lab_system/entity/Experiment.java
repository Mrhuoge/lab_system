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
import jakarta.validation.constraints.Max;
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
public class Experiment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Experiment code must not be blank")
    @Size(max = 50, message = "Experiment code must be at most 50 characters")
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @NotBlank(message = "Experiment name must not be blank")
    @Size(max = 100, message = "Experiment name must be at most 100 characters")
    @Column(nullable = false, length = 100)
    private String name;

    @Size(max = 500, message = "Experiment summary must be at most 500 characters")
    @Column(length = 500)
    private String summary;

    @Size(max = 255, message = "Cover URL must be at most 255 characters")
    @Column(length = 255)
    private String coverUrl;

    @Size(max = 100, message = "Category must be at most 100 characters")
    @Column(length = 100)
    private String category;

    @NotNull(message = "Experiment status must not be null")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExperimentStatus status = ExperimentStatus.ENABLED;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @NotNull(message = "Duration minutes must not be null")
    @Min(value = 30, message = "Duration minutes must be at least 30")
    @Max(value = 480, message = "Duration minutes must be at most 480")
    @Column(nullable = false)
    private Integer durationMinutes = 90;

    @NotNull(message = "Max participants must not be null")
    @Min(value = 1, message = "Max participants must be at least 1")
    @Max(value = 200, message = "Max participants must be at most 200")
    @Column(nullable = false)
    private Integer maxParticipants = 1;

    @NotBlank(message = "Location must not be blank")
    @Size(max = 100, message = "Location must be at most 100 characters")
    @Column(nullable = false, length = 100)
    private String location = "A505";

    @Size(max = 1000, message = "Precautions must be at most 1000 characters")
    @Column(length = 1000)
    private String precautions;

    @Size(max = 3000, message = "Steps must be at most 3000 characters")
    @Column(length = 3000)
    private String steps;

    @Column(nullable = false)
    private boolean approvalRequired;

    @Size(max = 255, message = "Bookable time slots must be at most 255 characters")
    @Column(length = 255)
    private String bookableTimeSlots;
}
