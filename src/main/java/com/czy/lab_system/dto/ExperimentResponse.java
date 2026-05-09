package com.czy.lab_system.dto;

import com.czy.lab_system.entity.ExperimentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class ExperimentResponse {
    private Long id;
    private String code;
    private String name;
    private String summary;
    private String coverUrl;
    private String category;
    private ExperimentStatus status;
    private Long createdByUserId;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer durationMinutes;
    private Integer maxParticipants;
    private String location;
    private String precautions;
    private String steps;
    private boolean approvalRequired;
    private String bookableTimeSlots;
    private List<ExperimentRequirementResponse> requirements;
}
