package com.czy.lab_system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ExperimentDeviceRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "experiment_id", nullable = false)
    @NotNull(message = "Experiment must not be null")
    private Experiment experiment;

    @ManyToOne(optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    @NotNull(message = "Device must not be null")
    private Device device;

    @NotNull(message = "Required quantity must not be null")
    @Min(value = 1, message = "Required quantity must be at least 1")
    @Column(nullable = false)
    private Integer requiredQuantity;

    @Column(nullable = false)
    private boolean required = true;

    @Size(max = 255, message = "Remark must be at most 255 characters")
    @Column(length = 255)
    private String remark;
}
