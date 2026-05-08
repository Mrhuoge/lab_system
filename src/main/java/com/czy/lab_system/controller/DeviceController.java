package com.czy.lab_system.controller;

import com.czy.lab_system.entity.Device;
import com.czy.lab_system.entity.DeviceStatus;
import com.czy.lab_system.service.DeviceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/device")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @PostMapping
    public ResponseEntity<Device> addDevice(@Valid @RequestBody Device device) {
        return new ResponseEntity<>(deviceService.addDevice(device), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Device>> getAllDevices() {
        return ResponseEntity.ok(deviceService.getAllDevices());
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<Device> getDeviceById(@PathVariable Long id) {
        return ResponseEntity.ok(deviceService.getDeviceById(id));
    }

    @GetMapping("/asset/{assetNumber}")
    public ResponseEntity<Device> getDeviceByAssetNumber(@PathVariable String assetNumber) {
        return ResponseEntity.ok(deviceService.getDeviceByAssetNumber(assetNumber));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Device>> getDeviceByStatus(@PathVariable DeviceStatus status) {
        return ResponseEntity.ok(deviceService.getDeviceByStatus(status));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Device>> getDeviceByName(@RequestParam String name) {
        return ResponseEntity.ok(deviceService.getDeviceByName(name));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDeviceStatistics() {
        return ResponseEntity.ok(deviceService.getDeviceStatistics());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Device> updateDevice(@PathVariable Long id, @Valid @RequestBody Device device) {
        return ResponseEntity.ok(deviceService.updateDevice(id, device));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDevice(@PathVariable Long id) {
        deviceService.deleteDevice(id);
        return ResponseEntity.noContent().build();
    }
}
