package com.czy.lab_system.controller;

import com.czy.lab_system.dto.CreateExperimentBookingRequest;
import com.czy.lab_system.dto.ExperimentBookingResponse;
import com.czy.lab_system.entity.ExperimentBookingStatus;
import com.czy.lab_system.service.ExperimentBookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/experiment-booking")
public class ExperimentBookingController {

    @Autowired
    private ExperimentBookingService bookingService;

    @PostMapping
    public ResponseEntity<ExperimentBookingResponse> createBooking(
            @Valid @RequestBody CreateExperimentBookingRequest request
    ) {
        return new ResponseEntity<>(bookingService.createBooking(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ExperimentBookingResponse>> getBookings(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) ExperimentBookingStatus status
    ) {
        if (userId != null) {
            return ResponseEntity.ok(bookingService.getBookingsByUser(userId));
        }
        if (status != null) {
            return ResponseEntity.ok(bookingService.getBookingsByStatus(status));
        }
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<ExperimentBookingResponse> getBookingById(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getBookingById(id));
    }

    @PutMapping("/id/{id}/approve")
    public ResponseEntity<ExperimentBookingResponse> approveBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.approveBooking(id));
    }

    @PutMapping("/id/{id}/reject")
    public ResponseEntity<ExperimentBookingResponse> rejectBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.rejectBooking(id));
    }

    @PutMapping("/id/{id}/cancel")
    public ResponseEntity<ExperimentBookingResponse> cancelBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelBooking(id));
    }

    @PutMapping("/id/{id}/complete")
    public ResponseEntity<ExperimentBookingResponse> completeBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.completeBooking(id));
    }
}
