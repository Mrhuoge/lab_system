package com.czy.lab_system.repository;

import com.czy.lab_system.entity.Device;
import com.czy.lab_system.entity.DeviceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    Device findByAssetNumber(String assetNumber);

    List<Device> findByNameContaining(String name);

    List<Device> findByStatus(DeviceStatus status);

    long countByStatus(DeviceStatus status);

    boolean existsByAssetNumber(String assetNumber);

    void deleteByAssetNumber(String assetNumber);
}
