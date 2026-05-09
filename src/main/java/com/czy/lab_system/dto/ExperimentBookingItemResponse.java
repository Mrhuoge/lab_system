package com.czy.lab_system.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ExperimentBookingItemResponse {
    private Long id;
    private Long deviceId;
    private String deviceAssetNumber;
    private String deviceName;
    private Integer requiredPerSet;
    private Integer experimentCount;
    private Integer requiredTotal;
}
