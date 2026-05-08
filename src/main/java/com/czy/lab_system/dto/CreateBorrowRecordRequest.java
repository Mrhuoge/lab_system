package com.czy.lab_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Date;

public class CreateBorrowRecordRequest {

    @NotNull(message = "Device id must not be null")
    private Long deviceId;

    @NotNull(message = "Borrower id must not be null")
    private Long borrowerId;

    @NotBlank(message = "Borrow reason must not be blank")
    @Size(max = 500, message = "Borrow reason must be at most 500 characters")
    private String borrowReason;

    @NotNull(message = "Borrow date must not be null")
    private Date borrowDate;

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public Long getBorrowerId() {
        return borrowerId;
    }

    public void setBorrowerId(Long borrowerId) {
        this.borrowerId = borrowerId;
    }

    public String getBorrowReason() {
        return borrowReason;
    }

    public void setBorrowReason(String borrowReason) {
        this.borrowReason = borrowReason;
    }

    public Date getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(Date borrowDate) {
        this.borrowDate = borrowDate;
    }
}
