package com.czy.lab_system.service;

import com.czy.lab_system.dto.CreateBorrowRecordRequest;
import com.czy.lab_system.entity.BorrowRecord;
import com.czy.lab_system.entity.BorrowStatus;
import com.czy.lab_system.entity.Device;
import com.czy.lab_system.entity.DeviceStatus;
import com.czy.lab_system.entity.User;
import com.czy.lab_system.repository.BorrowRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
public class BorrowRecordService {

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UserService userService;

    public BorrowRecord createBorrowRecord(CreateBorrowRecordRequest request) {
        Long deviceId = request.getDeviceId();
        Long userId = request.getBorrowerId();
        Device device = deviceService.getDeviceById(deviceId);
        User borrower = userService.getUserById(userId);

        if (borrowRecordRepository.existsByDeviceAndStatusIn(
                device,
                Arrays.asList(BorrowStatus.PENDING, BorrowStatus.APPROVED))) {
            throw new RuntimeException("Device already has an active borrow record");
        }

        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setDevice(device);
        borrowRecord.setBorrower(borrower);
        borrowRecord.setBorrowReason(request.getBorrowReason());
        borrowRecord.setBorrowDate(request.getBorrowDate());
        borrowRecord.setStatus(BorrowStatus.PENDING);

        return borrowRecordRepository.save(borrowRecord);
    }

    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRecordRepository.findAll();
    }

    public List<BorrowRecord> getBorrowRecordsByStatus(BorrowStatus status) {
        return borrowRecordRepository.findByStatus(status);
    }

    public List<BorrowRecord> getBorrowRecordsByUserId(Long userId) {
        User borrower = userService.getUserById(userId);
        return borrowRecordRepository.findByBorrower(borrower);
    }

    public BorrowRecord getBorrowRecordById(Long id) {
        return borrowRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Borrow record not found"));
    }

    public BorrowRecord approveBorrowRecord(Long id) {
        BorrowRecord borrowRecord = getBorrowRecordById(id);
        validatePendingStatus(borrowRecord);

        borrowRecord.setStatus(BorrowStatus.APPROVED);
        deviceService.updateDeviceStatus(borrowRecord.getDevice().getId(), DeviceStatus.IN_USE);

        return borrowRecordRepository.save(borrowRecord);
    }

    public BorrowRecord rejectBorrowRecord(Long id) {
        BorrowRecord borrowRecord = getBorrowRecordById(id);
        validatePendingStatus(borrowRecord);

        borrowRecord.setStatus(BorrowStatus.REJECTED);
        return borrowRecordRepository.save(borrowRecord);
    }

    public BorrowRecord returnBorrowRecord(Long id) {
        BorrowRecord borrowRecord = getBorrowRecordById(id);

        if (borrowRecord.getStatus() != BorrowStatus.APPROVED) {
            throw new RuntimeException("Borrow record is not approved");
        }

        borrowRecord.setStatus(BorrowStatus.RETURNED);
        borrowRecord.setReturnDate(new Date());
        deviceService.updateDeviceStatus(borrowRecord.getDevice().getId(), DeviceStatus.IDLE);

        return borrowRecordRepository.save(borrowRecord);
    }

    private void validatePendingStatus(BorrowRecord borrowRecord) {
        if (borrowRecord.getStatus() != BorrowStatus.PENDING) {
            throw new RuntimeException("Borrow record is not pending");
        }
    }
}
