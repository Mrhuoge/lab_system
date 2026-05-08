package com.czy.lab_system.controller;

import com.czy.lab_system.dto.CreateBorrowRecordRequest;
import com.czy.lab_system.entity.BorrowRecord;
import com.czy.lab_system.entity.BorrowStatus;
import com.czy.lab_system.service.BorrowRecordService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/borrow-record")
public class BorrowRecordController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    @PostMapping
    public ResponseEntity<BorrowRecord> createBorrowRecord(@Valid @RequestBody CreateBorrowRecordRequest request) {
        return new ResponseEntity<>(borrowRecordService.createBorrowRecord(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<BorrowRecord>> getAllBorrowRecords() {
        return ResponseEntity.ok(borrowRecordService.getAllBorrowRecords());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<BorrowRecord>> getBorrowRecordsByStatus(@PathVariable BorrowStatus status) {
        return ResponseEntity.ok(borrowRecordService.getBorrowRecordsByStatus(status));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BorrowRecord>> getBorrowRecordsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(borrowRecordService.getBorrowRecordsByUserId(userId));
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<BorrowRecord> getBorrowRecordById(@PathVariable Long id) {
        return ResponseEntity.ok(borrowRecordService.getBorrowRecordById(id));
    }

    @PutMapping("/id/{id}/approve")
    public ResponseEntity<BorrowRecord> approveBorrowRecord(@PathVariable Long id) {
        return ResponseEntity.ok(borrowRecordService.approveBorrowRecord(id));
    }

    @PutMapping("/id/{id}/reject")
    public ResponseEntity<BorrowRecord> rejectBorrowRecord(@PathVariable Long id) {
        return ResponseEntity.ok(borrowRecordService.rejectBorrowRecord(id));
    }

    @PutMapping("/id/{id}/return")
    public ResponseEntity<BorrowRecord> returnBorrowRecord(@PathVariable Long id) {
        return ResponseEntity.ok(borrowRecordService.returnBorrowRecord(id));
    }
}
