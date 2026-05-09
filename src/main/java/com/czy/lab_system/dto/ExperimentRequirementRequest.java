package com.czy.lab_system.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExperimentRequirementRequest {

    @NotNull(message = "Device id must not be null")
    private Long deviceId;

    @NotNull(message = "Required quantity must not be null")
    @Min(value = 1, message = "Required quantity must be at least 1")
    private Integer requiredQuantity;

    private boolean required = true;

    @Size(max = 255, message = "Remark must be at most 255 characters")
    private String remark;
}
