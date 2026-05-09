package com.czy.lab_system.dto;

import com.czy.lab_system.entity.ExperimentStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ExperimentUpsertRequest {

    @NotBlank(message = "Experiment code must not be blank")
    @Size(max = 50, message = "Experiment code must be at most 50 characters")
    private String code;

    @NotBlank(message = "Experiment name must not be blank")
    @Size(max = 100, message = "Experiment name must be at most 100 characters")
    private String name;

    @Size(max = 500, message = "Experiment summary must be at most 500 characters")
    private String summary;

    @Size(max = 255, message = "Cover URL must be at most 255 characters")
    private String coverUrl;

    @Size(max = 100, message = "Category must be at most 100 characters")
    private String category;

    @NotNull(message = "Experiment status must not be null")
    private ExperimentStatus status;

    @NotNull(message = "Created by user id must not be null")
    private Long createdByUserId;

    @NotNull(message = "Duration minutes must not be null")
    @Min(value = 30, message = "Duration minutes must be at least 30")
    @Max(value = 480, message = "Duration minutes must be at most 480")
    private Integer durationMinutes;

    @NotNull(message = "Max participants must not be null")
    @Min(value = 1, message = "Max participants must be at least 1")
    @Max(value = 200, message = "Max participants must be at most 200")
    private Integer maxParticipants;

    @NotBlank(message = "Location must not be blank")
    @Size(max = 100, message = "Location must be at most 100 characters")
    private String location;

    @Size(max = 1000, message = "Precautions must be at most 1000 characters")
    private String precautions;

    @Size(max = 3000, message = "Steps must be at most 3000 characters")
    private String steps;

    private boolean approvalRequired;

    @Size(max = 255, message = "Bookable time slots must be at most 255 characters")
    private String bookableTimeSlots;

    @Valid
    @NotNull(message = "Requirements must not be null")
    private List<ExperimentRequirementRequest> requirements = new ArrayList<>();
}
