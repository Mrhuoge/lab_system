package com.czy.lab_system.service;

import com.czy.lab_system.dto.ExperimentRequirementRequest;
import com.czy.lab_system.dto.ExperimentRequirementResponse;
import com.czy.lab_system.dto.ExperimentResponse;
import com.czy.lab_system.dto.ExperimentUpsertRequest;
import com.czy.lab_system.entity.Device;
import com.czy.lab_system.entity.Experiment;
import com.czy.lab_system.entity.ExperimentDeviceRequirement;
import com.czy.lab_system.entity.ExperimentStatus;
import com.czy.lab_system.entity.User;
import com.czy.lab_system.repository.ExperimentDeviceRequirementRepository;
import com.czy.lab_system.repository.ExperimentRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ExperimentService {

    @Autowired
    private ExperimentRepository experimentRepository;

    @Autowired
    private ExperimentDeviceRequirementRepository requirementRepository;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UserService userService;

    @Transactional
    public ExperimentResponse createExperiment(ExperimentUpsertRequest request) {
        if (experimentRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Experiment code already exists");
        }

        Experiment experiment = new Experiment();
        populateExperiment(experiment, request);
        Experiment savedExperiment = experimentRepository.save(experiment);
        replaceRequirements(savedExperiment, request.getRequirements());
        return toResponse(savedExperiment);
    }

    public List<ExperimentResponse> getAllExperiments() {
        return experimentRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<ExperimentResponse> getEnabledExperiments() {
        return experimentRepository.findByStatus(ExperimentStatus.ENABLED).stream().map(this::toResponse).toList();
    }

    public ExperimentResponse getExperimentById(Long id) {
        return toResponse(getExperimentEntity(id));
    }

    public List<ExperimentResponse> searchExperiments(String keyword, ExperimentStatus status, boolean enabledOnly) {
        List<Experiment> source;
        if (keyword != null && !keyword.isBlank()) {
            source = experimentRepository.findByNameContainingIgnoreCase(keyword.trim());
        } else if (enabledOnly) {
            source = experimentRepository.findByStatus(ExperimentStatus.ENABLED);
        } else if (status != null) {
            source = experimentRepository.findByStatus(status);
        } else {
            source = experimentRepository.findAll();
        }

        return source.stream()
                .filter(experiment -> status == null || experiment.getStatus() == status)
                .filter(experiment -> !enabledOnly || experiment.getStatus() == ExperimentStatus.ENABLED)
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ExperimentResponse updateExperiment(Long id, ExperimentUpsertRequest request) {
        Experiment experiment = getExperimentEntity(id);
        if (!experiment.getCode().equals(request.getCode()) && experimentRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Experiment code already exists");
        }

        populateExperiment(experiment, request);
        Experiment savedExperiment = experimentRepository.save(experiment);
        requirementRepository.deleteByExperiment(savedExperiment);
        replaceRequirements(savedExperiment, request.getRequirements());
        return toResponse(savedExperiment);
    }

    public ExperimentResponse updateExperimentStatus(Long id, ExperimentStatus status) {
        Experiment experiment = getExperimentEntity(id);
        experiment.setStatus(status);
        return toResponse(experimentRepository.save(experiment));
    }

    @Transactional
    public void deleteExperiment(Long id) {
        Experiment experiment = getExperimentEntity(id);
        requirementRepository.deleteByExperiment(experiment);
        experimentRepository.delete(experiment);
    }

    public Experiment getExperimentEntity(Long id) {
        return experimentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Experiment not found"));
    }

    public List<ExperimentDeviceRequirement> getRequirements(Experiment experiment) {
        return requirementRepository.findByExperiment(experiment);
    }

    public ExperimentResponse toResponse(Experiment experiment) {
        List<ExperimentRequirementResponse> requirements = requirementRepository.findByExperiment(experiment).stream()
                .map(requirement -> new ExperimentRequirementResponse(
                        requirement.getId(),
                        requirement.getDevice().getId(),
                        requirement.getDevice().getAssetNumber(),
                        requirement.getDevice().getName(),
                        requirement.getDevice().getStatus().name(),
                        requirement.getRequiredQuantity(),
                        requirement.isRequired(),
                        requirement.getRemark()
                ))
                .toList();

        User createdBy = experiment.getCreatedBy();
        return new ExperimentResponse(
                experiment.getId(),
                experiment.getCode(),
                experiment.getName(),
                experiment.getSummary(),
                experiment.getCoverUrl(),
                experiment.getCategory(),
                experiment.getStatus(),
                createdBy != null ? createdBy.getId() : null,
                createdBy != null ? createdBy.getRealName() : null,
                experiment.getCreatedAt(),
                experiment.getUpdatedAt(),
                experiment.getDurationMinutes(),
                experiment.getMaxParticipants(),
                experiment.getLocation(),
                experiment.getPrecautions(),
                experiment.getSteps(),
                experiment.isApprovalRequired(),
                experiment.getBookableTimeSlots(),
                requirements
        );
    }

    private void populateExperiment(Experiment experiment, ExperimentUpsertRequest request) {
        experiment.setCode(request.getCode());
        experiment.setName(request.getName());
        experiment.setSummary(request.getSummary());
        experiment.setCoverUrl(request.getCoverUrl());
        experiment.setCategory(request.getCategory());
        experiment.setStatus(request.getStatus());
        experiment.setDurationMinutes(request.getDurationMinutes());
        experiment.setMaxParticipants(request.getMaxParticipants());
        experiment.setLocation(request.getLocation());
        experiment.setPrecautions(request.getPrecautions());
        experiment.setSteps(request.getSteps());
        experiment.setApprovalRequired(request.isApprovalRequired());
        experiment.setBookableTimeSlots(request.getBookableTimeSlots());
        experiment.setCreatedBy(userService.getUserById(request.getCreatedByUserId()));
    }

    private void replaceRequirements(Experiment experiment, List<ExperimentRequirementRequest> requests) {
        List<ExperimentDeviceRequirement> requirements = new ArrayList<>();
        for (ExperimentRequirementRequest request : requests) {
            Device device = deviceService.getDeviceById(request.getDeviceId());
            ExperimentDeviceRequirement requirement = new ExperimentDeviceRequirement();
            requirement.setExperiment(experiment);
            requirement.setDevice(device);
            requirement.setRequiredQuantity(request.getRequiredQuantity());
            requirement.setRequired(request.isRequired());
            requirement.setRemark(request.getRemark());
            requirements.add(requirement);
        }
        requirementRepository.saveAll(requirements);
    }
}
