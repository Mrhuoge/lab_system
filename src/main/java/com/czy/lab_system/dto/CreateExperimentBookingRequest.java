package com.czy.lab_system.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CreateExperimentBookingRequest {

    @NotNull(message = "Experiment id must not be null")
    private Long experimentId;

    @NotNull(message = "User id must not be null")
    private Long userId;

    @NotNull(message = "Experiment count must not be null")
    @Min(value = 1, message = "Experiment count must be at least 1")
    private Integer experimentCount;

    @NotNull(message = "Participant count must not be null")
    @Min(value = 1, message = "Participant count must be at least 1")
    private Integer participantCount;

    @NotNull(message = "Start time must not be null")
    private LocalDateTime startTime;

    @NotNull(message = "End time must not be null")
    private LocalDateTime endTime;

    @Size(max = 500, message = "Remark must be at most 500 characters")
    private String remark;
}
