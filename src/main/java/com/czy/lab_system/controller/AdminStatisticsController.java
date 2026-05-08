package com.czy.lab_system.controller;

import com.czy.lab_system.service.AdminStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/stats")
public class AdminStatisticsController {

    @Autowired
    private AdminStatisticsService adminStatisticsService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDashboardStatistics() {
        return ResponseEntity.ok(adminStatisticsService.getDashboardStatistics());
    }

    @GetMapping("/devices/borrow-count")
    public ResponseEntity<List<Map<String, Object>>> getTopBorrowedDevices() {
        return ResponseEntity.ok(adminStatisticsService.getTopBorrowedDevices());
    }

    @GetMapping("/users/borrow-count")
    public ResponseEntity<List<Map<String, Object>>> getTopBorrowUsers() {
        return ResponseEntity.ok(adminStatisticsService.getTopBorrowUsers());
    }
}
