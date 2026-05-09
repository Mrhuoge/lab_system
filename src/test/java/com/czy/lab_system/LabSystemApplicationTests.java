package com.czy.lab_system;

import com.czy.lab_system.dto.CreateBorrowRecordRequest;
import com.czy.lab_system.dto.CreateExperimentBookingRequest;
import com.czy.lab_system.dto.ExperimentBookingResponse;
import com.czy.lab_system.dto.ExperimentRequirementRequest;
import com.czy.lab_system.dto.ExperimentResponse;
import com.czy.lab_system.dto.ExperimentUpsertRequest;
import com.czy.lab_system.dto.RegisterRequest;
import com.czy.lab_system.entity.BorrowRecord;
import com.czy.lab_system.entity.BorrowStatus;
import com.czy.lab_system.entity.Device;
import com.czy.lab_system.entity.DeviceStatus;
import com.czy.lab_system.entity.ExperimentApprovalStatus;
import com.czy.lab_system.entity.ExperimentBookingStatus;
import com.czy.lab_system.entity.ExperimentStatus;
import com.czy.lab_system.entity.User;
import com.czy.lab_system.entity.UserRole;
import com.czy.lab_system.repository.BorrowRecordRepository;
import com.czy.lab_system.repository.DeviceRepository;
import com.czy.lab_system.repository.DeviceReservationRepository;
import com.czy.lab_system.repository.ExperimentBookingItemRepository;
import com.czy.lab_system.repository.ExperimentBookingRepository;
import com.czy.lab_system.repository.ExperimentDeviceRequirementRepository;
import com.czy.lab_system.repository.ExperimentRepository;
import com.czy.lab_system.repository.UserRepository;
import com.czy.lab_system.service.BorrowRecordService;
import com.czy.lab_system.service.DeviceService;
import com.czy.lab_system.service.ExperimentBookingService;
import com.czy.lab_system.service.ExperimentService;
import com.czy.lab_system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class LabSystemApplicationTests {

    @Autowired
    private BorrowRecordService borrowRecordService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UserService userService;

    @Autowired
    private ExperimentService experimentService;

    @Autowired
    private ExperimentBookingService experimentBookingService;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExperimentRepository experimentRepository;

    @Autowired
    private ExperimentDeviceRequirementRepository experimentDeviceRequirementRepository;

    @Autowired
    private ExperimentBookingRepository experimentBookingRepository;

    @Autowired
    private ExperimentBookingItemRepository experimentBookingItemRepository;

    @Autowired
    private DeviceReservationRepository deviceReservationRepository;

    @BeforeEach
    void setUp() {
        deviceReservationRepository.deleteAll();
        experimentBookingItemRepository.deleteAll();
        experimentBookingRepository.deleteAll();
        experimentDeviceRequirementRepository.deleteAll();
        experimentRepository.deleteAll();
        borrowRecordRepository.deleteAll();
        deviceRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createBorrowRecordSetsPendingStatus() {
        Device device = createDevice("EQ-100");
        User user = createUser("student100", "student100@example.com", UserRole.STUDENT);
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
        User user = createUser("student101", "student101@example.com", UserRole.STUDENT);
        CreateBorrowRecordRequest request = createBorrowRequest(device.getId(), user.getId());

        borrowRecordService.createBorrowRecord(request);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> borrowRecordService.createBorrowRecord(request));

        assertEquals("Device already has an active borrow record", exception.getMessage());
    }

    @Test
    void approveBorrowRecordKeepsBorrowStatusWithoutMutatingDeviceLifecycle() {
        Device device = createDevice("EQ-102");
        User user = createUser("student102", "student102@example.com", UserRole.STUDENT);
        BorrowRecord borrowRecord = borrowRecordService.createBorrowRecord(createBorrowRequest(device.getId(), user.getId()));

        BorrowRecord approvedRecord = borrowRecordService.approveBorrowRecord(borrowRecord.getId());
        Device updatedDevice = deviceService.getDeviceById(device.getId());

        assertEquals(BorrowStatus.APPROVED, approvedRecord.getStatus());
        assertEquals(DeviceStatus.AVAILABLE, updatedDevice.getStatus());
    }

    @Test
    void returnBorrowRecordUpdatesStatusWithoutChangingDeviceLifecycleStatus() {
        Device device = createDevice("EQ-103");
        User user = createUser("student103", "student103@example.com", UserRole.STUDENT);
        BorrowRecord borrowRecord = borrowRecordService.createBorrowRecord(createBorrowRequest(device.getId(), user.getId()));
        borrowRecordService.approveBorrowRecord(borrowRecord.getId());

        BorrowRecord returnedRecord = borrowRecordService.returnBorrowRecord(borrowRecord.getId());
        Device updatedDevice = deviceService.getDeviceById(device.getId());

        assertEquals(BorrowStatus.RETURNED, returnedRecord.getStatus());
        assertNotNull(returnedRecord.getReturnDate());
        assertEquals(DeviceStatus.AVAILABLE, updatedDevice.getStatus());
    }

    @Test
    void authenticateReturnsUserForValidCredentials() {
        User user = createUser("student104", "student104@example.com", UserRole.STUDENT);

        User authenticatedUser = userService.authenticate("student104", "123456");

        assertEquals(user.getId(), authenticatedUser.getId());
        assertEquals(UserRole.STUDENT, authenticatedUser.getRole());
    }

    @Test
    void authenticateRejectsInvalidPassword() {
        createUser("student105", "student105@example.com", UserRole.STUDENT);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userService.authenticate("student105", "wrong-password"));

        assertEquals("Invalid username or password", exception.getMessage());
    }

    @Test
    void changePasswordUpdatesStoredPassword() {
        User user = createUser("student106", "student106@example.com", UserRole.STUDENT);

        userService.changePassword(user.getId(), "123456", "654321", "654321");
        User updatedUser = userService.getUserById(user.getId());

        assertEquals("654321", updatedUser.getPassword());
    }

    @Test
    void changePasswordRejectsWrongCurrentPassword() {
        User user = createUser("student107", "student107@example.com", UserRole.STUDENT);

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

    @Test
    void createExperimentPersistsRequirements() {
        User admin = createUser("admin200", "admin200@example.com", UserRole.ADMIN);
        Device device = createDevice("EQ-200");

        ExperimentResponse experiment = experimentService.createExperiment(createExperimentRequest(admin.getId(), device.getId(), true));

        assertNotNull(experiment.getId());
        assertEquals("EXP-" + device.getId(), experiment.getCode());
        assertEquals(1, experiment.getRequirements().size());
        assertEquals(device.getId(), experiment.getRequirements().get(0).getDeviceId());
    }

    @Test
    void teacherCanCreateBookingForApprovalRequiredExperiment() {
        User admin = createUser("admin201", "admin201@example.com", UserRole.ADMIN);
        User teacher = createUser("teacher201", "teacher201@example.com", UserRole.TEACHER);
        Device device = createDevice("EQ-201");
        ExperimentResponse experiment = experimentService.createExperiment(createExperimentRequest(admin.getId(), device.getId(), true));

        ExperimentBookingResponse booking = experimentBookingService.createBooking(
                createBookingRequest(experiment.getId(), teacher.getId(), 1, 1)
        );

        assertEquals(ExperimentApprovalStatus.PENDING, booking.getApprovalStatus());
        assertEquals(ExperimentBookingStatus.PENDING, booking.getBookingStatus());
        assertEquals(1, booking.getItems().size());
        assertTrue(booking.getReservations().isEmpty());
    }

    @Test
    void approveBookingCreatesDeviceReservation() {
        User admin = createUser("admin202", "admin202@example.com", UserRole.ADMIN);
        User teacher = createUser("teacher202", "teacher202@example.com", UserRole.TEACHER);
        Device device = createDevice("EQ-202");
        ExperimentResponse experiment = experimentService.createExperiment(createExperimentRequest(admin.getId(), device.getId(), true));
        ExperimentBookingResponse booking = experimentBookingService.createBooking(
                createBookingRequest(experiment.getId(), teacher.getId(), 1, 1)
        );

        ExperimentBookingResponse approved = experimentBookingService.approveBooking(booking.getId());

        assertEquals(ExperimentApprovalStatus.APPROVED, approved.getApprovalStatus());
        assertEquals(ExperimentBookingStatus.BOOKED, approved.getBookingStatus());
        assertEquals(1, approved.getReservations().size());
    }

    @Test
    void nonApprovalBookingImmediatelyCreatesReservation() {
        User admin = createUser("admin203", "admin203@example.com", UserRole.ADMIN);
        User teacher = createUser("teacher203", "teacher203@example.com", UserRole.TEACHER);
        Device device = createDevice("EQ-203");
        ExperimentResponse experiment = experimentService.createExperiment(createExperimentRequest(admin.getId(), device.getId(), false));

        ExperimentBookingResponse booking = experimentBookingService.createBooking(
                createBookingRequest(experiment.getId(), teacher.getId(), 1, 1)
        );

        assertEquals(ExperimentApprovalStatus.NOT_REQUIRED, booking.getApprovalStatus());
        assertEquals(ExperimentBookingStatus.BOOKED, booking.getBookingStatus());
        assertEquals(1, booking.getReservations().size());
    }

    @Test
    void bookingRejectsStudents() {
        User admin = createUser("admin204", "admin204@example.com", UserRole.ADMIN);
        User student = createUser("student204", "student204@example.com", UserRole.STUDENT);
        Device device = createDevice("EQ-204");
        ExperimentResponse experiment = experimentService.createExperiment(createExperimentRequest(admin.getId(), device.getId(), true));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> experimentBookingService.createBooking(createBookingRequest(experiment.getId(), student.getId(), 1, 1)));

        assertEquals("Only teachers can book experiments", exception.getMessage());
    }

    @Test
    void cancelledBookingReleasesReservations() {
        User admin = createUser("admin205", "admin205@example.com", UserRole.ADMIN);
        User teacher = createUser("teacher205", "teacher205@example.com", UserRole.TEACHER);
        Device device = createDevice("EQ-205");
        ExperimentResponse experiment = experimentService.createExperiment(createExperimentRequest(admin.getId(), device.getId(), false));
        ExperimentBookingResponse booking = experimentBookingService.createBooking(
                createBookingRequest(experiment.getId(), teacher.getId(), 1, 1)
        );

        ExperimentBookingResponse cancelled = experimentBookingService.cancelBooking(booking.getId());

        assertEquals(ExperimentBookingStatus.CANCELLED, cancelled.getBookingStatus());
        assertEquals("CANCELLED", cancelled.getReservations().get(0).getStatus().name());
    }

    private Device createDevice(String assetNumber) {
        Device device = new Device();
        device.setAssetNumber(assetNumber);
        device.setName("Test Device");
        device.setModel("Model");
        device.setManufacturer("Maker");
        device.setPurchaseDate(new Date());
        device.setStatus(DeviceStatus.AVAILABLE);
        device.setSpecifications("Spec");
        return deviceService.addDevice(device);
    }

    private User createUser(String username, String email, UserRole role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("123456");
        user.setRealName("Test User");
        user.setEmail(email);
        user.setRole(role);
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

    private ExperimentUpsertRequest createExperimentRequest(Long adminId, Long deviceId, boolean approvalRequired) {
        ExperimentRequirementRequest requirement = new ExperimentRequirementRequest();
        requirement.setDeviceId(deviceId);
        requirement.setRequiredQuantity(1);
        requirement.setRequired(true);
        requirement.setRemark("Core device");

        ExperimentUpsertRequest request = new ExperimentUpsertRequest();
        request.setCode("EXP-" + deviceId);
        request.setName("Physics Experiment " + deviceId);
        request.setSummary("A simple experiment");
        request.setCoverUrl("https://example.com/cover.png");
        request.setCategory("Physics");
        request.setStatus(ExperimentStatus.ENABLED);
        request.setCreatedByUserId(adminId);
        request.setDurationMinutes(90);
        request.setMaxParticipants(20);
        request.setLocation("A505");
        request.setPrecautions("Wear gloves");
        request.setSteps("Step 1 -> Step 2");
        request.setApprovalRequired(approvalRequired);
        request.setBookableTimeSlots("09:00,14:00");
        request.setRequirements(List.of(requirement));
        return request;
    }

    private CreateExperimentBookingRequest createBookingRequest(Long experimentId, Long userId, Integer experimentCount, Integer participantCount) {
        CreateExperimentBookingRequest request = new CreateExperimentBookingRequest();
        request.setExperimentId(experimentId);
        request.setUserId(userId);
        request.setExperimentCount(experimentCount);
        request.setParticipantCount(participantCount);
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
        request.setStartTime(start);
        request.setEndTime(start.plusMinutes(90));
        request.setRemark("Need projector");
        return request;
    }
}
