package com.czy.lab_system.repository;

import com.czy.lab_system.entity.Experiment;
import com.czy.lab_system.entity.ExperimentDeviceRequirement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExperimentDeviceRequirementRepository extends JpaRepository<ExperimentDeviceRequirement, Long> {
    List<ExperimentDeviceRequirement> findByExperiment(Experiment experiment);

    void deleteByExperiment(Experiment experiment);
}
