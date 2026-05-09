package com.czy.lab_system.repository;

import com.czy.lab_system.entity.Experiment;
import com.czy.lab_system.entity.ExperimentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExperimentRepository extends JpaRepository<Experiment, Long> {
    boolean existsByCode(String code);

    List<Experiment> findByStatus(ExperimentStatus status);

    List<Experiment> findByNameContainingIgnoreCase(String name);
}
