package com.czy.lab_system.service;

import com.czy.lab_system.entity.Device;
import com.czy.lab_system.entity.DeviceStatus;
import com.czy.lab_system.repository.DeviceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeviceService {

    @Autowired
    private DeviceRepository deviceRepository;

    public Device addDevice(Device device) {
        if (deviceRepository.existsByAssetNumber(device.getAssetNumber())) {
            throw new RuntimeException("Asset number already exists");
        }
        return deviceRepository.save(device);
    }

    public List<Device> getAllDevices() {
        return deviceRepository.findAll();
    }

    public Device getDeviceById(Long id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Device not found"));
    }

    public Device getDeviceByAssetNumber(String assetNumber) {
        Device device = deviceRepository.findByAssetNumber(assetNumber);
        if (device == null) {
            throw new RuntimeException("Device not found");
        }
        return device;
    }

    public List<Device> getDeviceByStatus(DeviceStatus status) {
        return deviceRepository.findByStatus(status);
    }

    public List<Device> getDeviceByName(String name) {
        return deviceRepository.findByNameContaining(name);
    }

    public Map<String, Object> getDeviceStatistics() {
        Map<String, Object> statistics = new LinkedHashMap<>();
        Map<String, Long> statusCounts = new LinkedHashMap<>();

        statusCounts.put("AVAILABLE", deviceRepository.countByStatus(DeviceStatus.AVAILABLE));
        statusCounts.put("MAINTENANCE", deviceRepository.countByStatus(DeviceStatus.MAINTENANCE));
        statusCounts.put("FAULTY", deviceRepository.countByStatus(DeviceStatus.FAULTY));
        statusCounts.put("SCRAPPED", deviceRepository.countByStatus(DeviceStatus.SCRAPPED));

        statistics.put("total", deviceRepository.count());
        statistics.put("statusCounts", statusCounts);

        return statistics;
    }

    public Device updateDeviceStatus(Long id, DeviceStatus status) {
        Device device = getDeviceById(id);
        device.setStatus(status);
        return deviceRepository.save(device);
    }

    public boolean isOperational(Device device) {
        return device.getStatus() == DeviceStatus.AVAILABLE;
    }

    public Device updateDevice(Long id, Device device) {
        Device existingDevice = getDeviceById(id);

        if (!existingDevice.getAssetNumber().equals(device.getAssetNumber())
                && deviceRepository.existsByAssetNumber(device.getAssetNumber())) {
            throw new RuntimeException("Asset number already exists");
        }

        existingDevice.setAssetNumber(device.getAssetNumber());
        existingDevice.setName(device.getName());
        existingDevice.setModel(device.getModel());
        existingDevice.setManufacturer(device.getManufacturer());
        existingDevice.setPurchaseDate(device.getPurchaseDate());
        existingDevice.setStatus(device.getStatus());
        existingDevice.setSpecifications(device.getSpecifications());

        return deviceRepository.save(existingDevice);
    }

    public void deleteDevice(Long id) {
        Device device = getDeviceById(id);
        deviceRepository.delete(device);
    }
}
