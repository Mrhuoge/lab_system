package com.czy.lab_system.dto;

import com.czy.lab_system.entity.DeviceReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class DeviceReservationResponse {
    private Long id;
    private Long deviceId;
    private String deviceAssetNumber;
    private String deviceName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private DeviceReservationStatus status;
}
