package com.czy.lab_system;

import com.czy.lab_system.dto.CreateBorrowRecordRequest;
import com.czy.lab_system.dto.RegisterRequest;
import com.czy.lab_system.entity.BorrowRecord;
import com.czy.lab_system.entity.BorrowStatus;
import com.czy.lab_system.entity.Device;
import com.czy.lab_system.entity.DeviceStatus;
import com.czy.lab_system.entity.User;
import com.czy.lab_system.entity.UserRole;
import com.czy.lab_system.repository.BorrowRecordRepository;
import com.czy.lab_system.repository.DeviceRepository;
import com.czy.lab_system.repository.UserRepository;
import com.czy.lab_system.service.BorrowRecordService;
import com.czy.lab_system.service.DeviceService;
import com.czy.lab_system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class LabSystemApplicationTests {

    @Autowired
    private BorrowRecordService borrowRecordService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UserService userService;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        borrowRecordRepository.deleteAll();
        deviceRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createBorrowRecordSetsPendingStatus() {
        Device device = createDevice("EQ-100");
        User user = createUser("student100", "student100@example.com");
        CreateBorrowRecordRequest request = createBorrowRequest(device.getId(), user.getId());

        BorrowRecord borrowRecord = borrowRecordService.createBorrowRecord(request);

        assertNotNull(borrowRecord.getId());
        assertEquals(BorrowStatus.PENDING, borrowRecord.getStatus());
        assertEquals(device.getId(), borrowRecord.getDevice().getId());
        assertEquals(user.getId(), borrowRecord.getBorrower().getId());
    }

    @Test
    void createBorrowRecordRejectsDuplicateActiveApplication() {
        Device device = createDevice("EQ-101");
        User user = createUser("student101", "student101@example.com");
        CreateBorrowRecordRequest request = createBorrowRequest(device.getId(), user.getId());

        borrowRecordService.createBorrowRecord(request);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> borrowRecordService.createBorrowRecord(request));

        assertEquals("Device already has an active borrow record", exception.getMessage());
    }

    @Test
    void approveBorrowRecordUpdatesDeviceStatus() {
        Device device = createDevice("EQ-102");
        User user = createUser("student102", "student102@example.com");
        BorrowRecord borrowRecord = borrowRecordService.createBorrowRecord(createBorrowRequest(device.getId(), user.getId()));

        BorrowRecord approvedRecord = borrowRecordService.approveBorrowRecord(borrowRecord.getId());
        Device updatedDevice = deviceService.getDeviceById(device.getId());

        assertEquals(BorrowStatus.APPROVED, approvedRecord.getStatus());
        assertEquals(DeviceStatus.IN_USE, updatedDevice.getStatus());
    }

    @Test
    void returnBorrowRecordUpdatesStatusAndDeviceStatus() {
        Device device = createDevice("EQ-103");
        User user = createUser("student103", "student103@example.com");
        BorrowRecord borrowRecord = borrowRecordService.createBorrowRecord(createBorrowRequest(device.getId(), user.getId()));
        borrowRecordService.approveBorrowRecord(borrowRecord.getId());

        BorrowRecord returnedRecord = borrowRecordService.returnBorrowRecord(borrowRecord.getId());
        Device updatedDevice = deviceService.getDeviceById(device.getId());

        assertEquals(BorrowStatus.RETURNED, returnedRecord.getStatus());
        assertNotNull(returnedRecord.getReturnDate());
        assertEquals(DeviceStatus.IDLE, updatedDevice.getStatus());
    }

    @Test
    void authenticateReturnsUserForValidCredentials() {
        User user = createUser("student104", "student104@example.com");

        User authenticatedUser = userService.authenticate("student104", "123456");

        assertEquals(user.getId(), authenticatedUser.getId());
        assertEquals(UserRole.STUDENT, authenticatedUser.getRole());
    }

    @Test
    void authenticateRejectsInvalidPassword() {
        createUser("student105", "student105@example.com");

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userService.authenticate("student105", "wrong-password"));

        assertEquals("Invalid username or password", exception.getMessage());
    }

    @Test
    void changePasswordUpdatesStoredPassword() {
        User user = createUser("student106", "student106@example.com");

        userService.changePassword(user.getId(), "123456", "654321", "654321");
        User updatedUser = userService.getUserById(user.getId());

        assertEquals("654321", updatedUser.getPassword());
    }

    @Test
    void changePasswordRejectsWrongCurrentPassword() {
        User user = createUser("student107", "student107@example.com");

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userService.changePassword(user.getId(), "wrong", "654321", "654321"));

        assertEquals("Current password is incorrect", exception.getMessage());
    }

    @Test
    void registerCreatesStudentUser() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("student108");
        request.setPassword("123456");
        request.setRealName("Student 108");
        request.setEmail("student108@example.com");
        request.setRole(UserRole.STUDENT);

        User user = userService.register(request);

        assertNotNull(user.getId());
        assertEquals(UserRole.STUDENT, user.getRole());
    }

    @Test
    void registerRejectsAdminRole() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("admin108");
        request.setPassword("123456");
        request.setRealName("Admin 108");
        request.setEmail("admin108@example.com");
        request.setRole(UserRole.ADMIN);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userService.register(request));

        assertEquals("Public registration cannot create admin accounts", exception.getMessage());
    }

    private Device createDevice(String assetNumber) {
        Device device = new Device();
        device.setAssetNumber(assetNumber);
        device.setName("Test Device");
        device.setModel("Model");
        device.setManufacturer("Maker");
        device.setPurchaseDate(new Date());
        device.setStatus(DeviceStatus.IDLE);
        device.setSpecifications("Spec");
        return deviceService.addDevice(device);
    }

    private User createUser(String username, String email) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("123456");
        user.setRealName("Test User");
        user.setEmail(email);
        user.setRole(UserRole.STUDENT);
        return userService.addUser(user);
    }

    private CreateBorrowRecordRequest createBorrowRequest(Long deviceId, Long userId) {
        CreateBorrowRecordRequest request = new CreateBorrowRecordRequest();
        request.setDeviceId(deviceId);
        request.setBorrowerId(userId);
        request.setBorrowReason("Course experiment");
        request.setBorrowDate(new Date());
        return request;
    }
}
