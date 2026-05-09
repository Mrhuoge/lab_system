package com.czy.lab_system.dto;

import com.czy.lab_system.entity.ExperimentApprovalStatus;
import com.czy.lab_system.entity.ExperimentBookingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class ExperimentBookingResponse {
    private Long id;
    private String bookingNo;
    private Long experimentId;
    private String experimentName;
    private String experimentDescription;
    private Long userId;
    private String username;
    private String realName;
    private Integer experimentCount;
    private Integer participantCount;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean approvalRequired;
    private ExperimentApprovalStatus approvalStatus;
    private ExperimentBookingStatus bookingStatus;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ExperimentBookingItemResponse> items;
    private List<DeviceReservationResponse> reservations;
}
