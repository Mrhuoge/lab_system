package com.czy.lab_system.controller;

import com.czy.lab_system.dto.ExperimentResponse;
import com.czy.lab_system.dto.ExperimentUpsertRequest;
import com.czy.lab_system.entity.ExperimentStatus;
import com.czy.lab_system.service.ExperimentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/experiment")
public class ExperimentController {

    @Autowired
    private ExperimentService experimentService;

    @PostMapping
    public ResponseEntity<ExperimentResponse> createExperiment(@Valid @RequestBody ExperimentUpsertRequest request) {
        return new ResponseEntity<>(experimentService.createExperiment(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ExperimentResponse>> getExperiments(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ExperimentStatus status,
            @RequestParam(defaultValue = "false") boolean enabledOnly
    ) {
        return ResponseEntity.ok(experimentService.searchExperiments(keyword, status, enabledOnly));
    }

    @GetMapping("/enabled")
    public ResponseEntity<List<ExperimentResponse>> getEnabledExperiments() {
        return ResponseEntity.ok(experimentService.getEnabledExperiments());
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<ExperimentResponse> getExperimentById(@PathVariable Long id) {
        return ResponseEntity.ok(experimentService.getExperimentById(id));
    }

    @PutMapping("/id/{id}")
    public ResponseEntity<ExperimentResponse> updateExperiment(
            @PathVariable Long id,
            @Valid @RequestBody ExperimentUpsertRequest request
    ) {
        return ResponseEntity.ok(experimentService.updateExperiment(id, request));
    }

    @PatchMapping("/id/{id}/status")
    public ResponseEntity<ExperimentResponse> updateExperimentStatus(
            @PathVariable Long id,
            @RequestParam ExperimentStatus status
    ) {
        return ResponseEntity.ok(experimentService.updateExperimentStatus(id, status));
    }

    @DeleteMapping("/id/{id}")
    public ResponseEntity<Void> deleteExperiment(@PathVariable Long id) {
        experimentService.deleteExperiment(id);
        return ResponseEntity.noContent().build();
    }
}
