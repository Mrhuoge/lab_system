package com.czy.lab_system.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ExperimentRequirementResponse {
    private Long id;
    private Long deviceId;
    private String deviceAssetNumber;
    private String deviceName;
    private String deviceStatus;
    private Integer requiredQuantity;
    private boolean required;
    private String remark;
}
