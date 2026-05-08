package com.czy.lab_system.repository;

import com.czy.lab_system.entity.BorrowRecord;
import com.czy.lab_system.entity.BorrowStatus;
import com.czy.lab_system.entity.Device;
import com.czy.lab_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    List<BorrowRecord> findByStatus(BorrowStatus status);

    boolean existsByDeviceAndStatusIn(Device device, List<BorrowStatus> statuses);

    List<BorrowRecord> findByBorrower(User borrower);
}
