package com.czy.lab_system.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Getter
@Setter
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Asset number must not be blank")
    @Size(max = 50, message = "Asset number must be at most 50 characters")
    @Column(nullable = false, unique = true)
    private String assetNumber;

    @NotBlank(message = "Name must not be blank")
    @Size(max = 100, message = "Name must be at most 100 characters")
    @Column(nullable = false)
    private String name;

    @Size(max = 100, message = "Model must be at most 100 characters")
    private String model;

    @Size(max = 100, message = "Manufacturer must be at most 100 characters")
    private String manufacturer;

    @NotNull(message = "Purchase date must not be null")
    @Temporal(TemporalType.DATE)
    private Date purchaseDate;

    @NotNull(message = "Status must not be null")
    @Enumerated(EnumType.STRING)
    private DeviceStatus status;

    @Size(max = 500, message = "Specifications must be at most 500 characters")
    private String specifications;
}
