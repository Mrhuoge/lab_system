package com.czy.lab_system.service;

import com.czy.lab_system.entity.BorrowRecord;
import com.czy.lab_system.entity.BorrowStatus;
import com.czy.lab_system.entity.Device;
import com.czy.lab_system.entity.ExperimentApprovalStatus;
import com.czy.lab_system.entity.ExperimentBookingStatus;
import com.czy.lab_system.entity.User;
import com.czy.lab_system.repository.BorrowRecordRepository;
import com.czy.lab_system.repository.DeviceRepository;
import com.czy.lab_system.repository.ExperimentBookingRepository;
import com.czy.lab_system.repository.ExperimentRepository;
import com.czy.lab_system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminStatisticsService {

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private ExperimentRepository experimentRepository;

    @Autowired
    private ExperimentBookingRepository experimentBookingRepository;

    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> statistics = new LinkedHashMap<>();

        statistics.put("deviceCount", deviceRepository.count());
        statistics.put("userCount", userRepository.count());
        statistics.put("borrowRecordCount", borrowRecordRepository.count());
        statistics.put("pendingBorrowCount", borrowRecordRepository.findByStatus(BorrowStatus.PENDING).size());
        statistics.put("approvedBorrowCount", borrowRecordRepository.findByStatus(BorrowStatus.APPROVED).size());
        statistics.put("returnedBorrowCount", borrowRecordRepository.findByStatus(BorrowStatus.RETURNED).size());
        statistics.put("rejectedBorrowCount", borrowRecordRepository.findByStatus(BorrowStatus.REJECTED).size());
        statistics.put("experimentCount", experimentRepository.count());
        statistics.put("experimentBookingCount", experimentBookingRepository.count());
        statistics.put("pendingExperimentBookingCount", experimentBookingRepository.findByBookingStatus(ExperimentBookingStatus.PENDING).size());
        statistics.put("bookedExperimentCount", experimentBookingRepository.findByBookingStatus(ExperimentBookingStatus.BOOKED).size());
        statistics.put("completedExperimentCount", experimentBookingRepository.findByBookingStatus(ExperimentBookingStatus.COMPLETED).size());
        statistics.put("rejectedExperimentBookingCount", experimentBookingRepository.findByBookingStatus(ExperimentBookingStatus.REJECTED).size());
        statistics.put("topBorrowedDevices", getTopBorrowedDevices());
        statistics.put("topBorrowUsers", getTopBorrowUsers());

        return statistics;
    }

    public List<Map<String, Object>> getTopBorrowedDevices() {
        Map<Long, Long> borrowCountMap = new LinkedHashMap<>();

        for (BorrowRecord record : borrowRecordRepository.findAll()) {
            Long deviceId = record.getDevice().getId();
            borrowCountMap.put(deviceId, borrowCountMap.getOrDefault(deviceId, 0L) + 1);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Device device : deviceRepository.findAll()) {
            if (borrowCountMap.containsKey(device.getId())) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("deviceId", device.getId());
                item.put("assetNumber", device.getAssetNumber());
                item.put("name", device.getName());
                item.put("borrowCount", borrowCountMap.get(device.getId()));
                result.add(item);
            }
        }

        result.sort(Comparator.comparingLong(item -> -((Long) item.get("borrowCount"))));
        return result;
    }

    public List<Map<String, Object>> getTopBorrowUsers() {
        Map<Long, Long> borrowCountMap = new LinkedHashMap<>();

        for (BorrowRecord record : borrowRecordRepository.findAll()) {
            Long userId = record.getBorrower().getId();
            borrowCountMap.put(userId, borrowCountMap.getOrDefault(userId, 0L) + 1);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (User user : userRepository.findAll()) {
            if (borrowCountMap.containsKey(user.getId())) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("userId", user.getId());
                item.put("username", user.getUsername());
                item.put("realName", user.getRealName());
                item.put("borrowCount", borrowCountMap.get(user.getId()));
                result.add(item);
            }
        }

        result.sort(Comparator.comparingLong(item -> -((Long) item.get("borrowCount"))));
        return result;
    }
}
