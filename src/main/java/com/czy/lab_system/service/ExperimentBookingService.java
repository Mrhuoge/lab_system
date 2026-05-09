package com.czy.lab_system.service;

import com.czy.lab_system.dto.CreateExperimentBookingRequest;
import com.czy.lab_system.dto.DeviceReservationResponse;
import com.czy.lab_system.dto.ExperimentBookingItemResponse;
import com.czy.lab_system.dto.ExperimentBookingResponse;
import com.czy.lab_system.entity.Device;
import com.czy.lab_system.entity.DeviceReservation;
import com.czy.lab_system.entity.DeviceReservationStatus;
import com.czy.lab_system.entity.Experiment;
import com.czy.lab_system.entity.ExperimentApprovalStatus;
import com.czy.lab_system.entity.ExperimentBooking;
import com.czy.lab_system.entity.ExperimentBookingItem;
import com.czy.lab_system.entity.ExperimentBookingStatus;
import com.czy.lab_system.entity.ExperimentDeviceRequirement;
import com.czy.lab_system.entity.ExperimentStatus;
import com.czy.lab_system.entity.User;
import com.czy.lab_system.entity.UserRole;
import com.czy.lab_system.repository.DeviceReservationRepository;
import com.czy.lab_system.repository.ExperimentBookingItemRepository;
import com.czy.lab_system.repository.ExperimentBookingRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

@Service
public class ExperimentBookingService {

    private static final EnumSet<DeviceReservationStatus> ACTIVE_RESERVATION_STATUSES =
            EnumSet.of(DeviceReservationStatus.RESERVED, DeviceReservationStatus.ACTIVE);

    @Autowired
    private ExperimentBookingRepository bookingRepository;

    @Autowired
    private ExperimentBookingItemRepository bookingItemRepository;

    @Autowired
    private DeviceReservationRepository deviceReservationRepository;

    @Autowired
    private ExperimentService experimentService;

    @Autowired
    private UserService userService;

    @Autowired
    private DeviceService deviceService;

    @Transactional
    public ExperimentBookingResponse createBooking(CreateExperimentBookingRequest request) {
        Experiment experiment = experimentService.getExperimentEntity(request.getExperimentId());
        User user = userService.getUserById(request.getUserId());

        validateUserCanBook(user);
        validateExperimentBookable(experiment);
        validateBookingTime(experiment, request.getStartTime(), request.getEndTime());

        List<ExperimentDeviceRequirement> requirements = experimentService.getRequirements(experiment);
        if (requirements.isEmpty()) {
            throw new RuntimeException("Experiment has no device requirements");
        }

        ensureAvailability(requirements, request.getExperimentCount(), request.getStartTime(), request.getEndTime());

        ExperimentBooking booking = new ExperimentBooking();
        booking.setBookingNo(generateBookingNo());
        booking.setExperiment(experiment);
        booking.setUser(user);
        booking.setExperimentName(experiment.getName());
        booking.setExperimentDescription(experiment.getSummary());
        booking.setExperimentCount(request.getExperimentCount());
        booking.setParticipantCount(request.getParticipantCount());
        booking.setStartTime(request.getStartTime());
        booking.setEndTime(request.getEndTime());
        booking.setApprovalRequired(experiment.isApprovalRequired());
        booking.setApprovalStatus(experiment.isApprovalRequired() ? ExperimentApprovalStatus.PENDING : ExperimentApprovalStatus.NOT_REQUIRED);
        booking.setBookingStatus(experiment.isApprovalRequired() ? ExperimentBookingStatus.PENDING : ExperimentBookingStatus.BOOKED);
        booking.setRemark(request.getRemark());

        ExperimentBooking savedBooking = bookingRepository.save(booking);
        createBookingItems(savedBooking, requirements);
        if (!savedBooking.isApprovalRequired()) {
            createReservations(savedBooking, DeviceReservationStatus.ACTIVE);
        }

        return toResponse(savedBooking);
    }

    public List<ExperimentBookingResponse> getAllBookings() {
        return bookingRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    public List<ExperimentBookingResponse> getBookingsByUser(Long userId) {
        User user = userService.getUserById(userId);
        return bookingRepository.findByUserOrderByCreatedAtDesc(user).stream().map(this::toResponse).toList();
    }

    public ExperimentBookingResponse getBookingById(Long id) {
        return toResponse(getBookingEntity(id));
    }

    public List<ExperimentBookingResponse> getBookingsByStatus(ExperimentBookingStatus status) {
        return bookingRepository.findByBookingStatus(status).stream().map(this::toResponse).toList();
    }

    @Transactional
    public ExperimentBookingResponse approveBooking(Long id) {
        ExperimentBooking booking = getBookingEntity(id);
        if (booking.getApprovalStatus() != ExperimentApprovalStatus.PENDING || booking.getBookingStatus() != ExperimentBookingStatus.PENDING) {
            throw new RuntimeException("Experiment booking is not pending approval");
        }

        List<ExperimentDeviceRequirement> requirements = experimentService.getRequirements(booking.getExperiment());
        ensureAvailability(requirements, booking.getExperimentCount(), booking.getStartTime(), booking.getEndTime());

        booking.setApprovalStatus(ExperimentApprovalStatus.APPROVED);
        booking.setBookingStatus(ExperimentBookingStatus.BOOKED);
        ExperimentBooking savedBooking = bookingRepository.save(booking);
        createReservations(savedBooking, DeviceReservationStatus.ACTIVE);
        return toResponse(savedBooking);
    }

    @Transactional
    public ExperimentBookingResponse rejectBooking(Long id) {
        ExperimentBooking booking = getBookingEntity(id);
        if (booking.getApprovalStatus() != ExperimentApprovalStatus.PENDING || booking.getBookingStatus() != ExperimentBookingStatus.PENDING) {
            throw new RuntimeException("Experiment booking cannot be rejected");
        }

        booking.setApprovalStatus(ExperimentApprovalStatus.REJECTED);
        booking.setBookingStatus(ExperimentBookingStatus.REJECTED);
        return toResponse(bookingRepository.save(booking));
    }

    @Transactional
    public ExperimentBookingResponse cancelBooking(Long id) {
        ExperimentBooking booking = getBookingEntity(id);
        if (!(booking.getBookingStatus() == ExperimentBookingStatus.PENDING || booking.getBookingStatus() == ExperimentBookingStatus.BOOKED)) {
            throw new RuntimeException("Experiment booking cannot be cancelled");
        }

        booking.setBookingStatus(ExperimentBookingStatus.CANCELLED);
        if (booking.getApprovalStatus() == ExperimentApprovalStatus.PENDING) {
            booking.setApprovalStatus(ExperimentApprovalStatus.REJECTED);
        }
        updateReservationStatuses(booking, DeviceReservationStatus.CANCELLED);
        return toResponse(bookingRepository.save(booking));
    }

    @Transactional
    public ExperimentBookingResponse completeBooking(Long id) {
        ExperimentBooking booking = getBookingEntity(id);
        if (booking.getBookingStatus() != ExperimentBookingStatus.BOOKED) {
            throw new RuntimeException("Experiment booking cannot be completed");
        }

        booking.setBookingStatus(ExperimentBookingStatus.COMPLETED);
        updateReservationStatuses(booking, DeviceReservationStatus.COMPLETED);
        return toResponse(bookingRepository.save(booking));
    }

    public ExperimentBooking getBookingEntity(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Experiment booking not found"));
    }

    public ExperimentBookingResponse toResponse(ExperimentBooking booking) {
        List<ExperimentBookingItemResponse> itemResponses = bookingItemRepository.findByBooking(booking).stream()
                .map(item -> new ExperimentBookingItemResponse(
                        item.getId(),
                        item.getDevice().getId(),
                        item.getDevice().getAssetNumber(),
                        item.getDevice().getName(),
                        item.getRequiredPerSet(),
                        item.getExperimentCount(),
                        item.getRequiredTotal()
                ))
                .toList();

        List<DeviceReservationResponse> reservationResponses = deviceReservationRepository.findByBooking(booking).stream()
                .map(reservation -> new DeviceReservationResponse(
                        reservation.getId(),
                        reservation.getDevice().getId(),
                        reservation.getDevice().getAssetNumber(),
                        reservation.getDevice().getName(),
                        reservation.getStartTime(),
                        reservation.getEndTime(),
                        reservation.getStatus()
                ))
                .toList();

        return new ExperimentBookingResponse(
                booking.getId(),
                booking.getBookingNo(),
                booking.getExperiment().getId(),
                booking.getExperimentName(),
                booking.getExperimentDescription(),
                booking.getUser().getId(),
                booking.getUser().getUsername(),
                booking.getUser().getRealName(),
                booking.getExperimentCount(),
                booking.getParticipantCount(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.isApprovalRequired(),
                booking.getApprovalStatus(),
                booking.getBookingStatus(),
                booking.getRemark(),
                booking.getCreatedAt(),
                booking.getUpdatedAt(),
                itemResponses,
                reservationResponses
        );
    }

    private void validateUserCanBook(User user) {
        if (user.getRole() != UserRole.TEACHER) {
            throw new RuntimeException("Only teachers can book experiments");
        }
    }

    private void validateExperimentBookable(Experiment experiment) {
        if (experiment.getStatus() != ExperimentStatus.ENABLED) {
            throw new RuntimeException("Experiment is disabled");
        }
    }

    private void validateBookingTime(Experiment experiment, LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
            throw new RuntimeException("Experiment booking time is invalid");
        }

        if (!startTime.isAfter(LocalDateTime.now().minusMinutes(1))) {
            throw new RuntimeException("Experiment booking time is invalid");
        }

        long actualMinutes = Duration.between(startTime, endTime).toMinutes();
        if (actualMinutes != experiment.getDurationMinutes()) {
            throw new RuntimeException("Experiment booking time is invalid");
        }

        String slots = experiment.getBookableTimeSlots();
        if (slots != null && !slots.isBlank()) {
            String target = startTime.toLocalTime().toString();
            boolean allowed = List.of(slots.split(",")).stream()
                    .map(String::trim)
                    .filter(value -> !value.isBlank())
                    .anyMatch(value -> value.equals(target));
            if (!allowed) {
                throw new RuntimeException("Requested time is outside the allowed booking slots");
            }
        }
    }

    private void ensureAvailability(
            List<ExperimentDeviceRequirement> requirements,
            Integer experimentCount,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        for (ExperimentDeviceRequirement requirement : requirements) {
            Device device = requirement.getDevice();
            if (!deviceService.isOperational(device)) {
                throw new RuntimeException("Insufficient device availability");
            }

            int requiredTotal = requirement.getRequiredQuantity() * experimentCount;
            long occupied = deviceReservationRepository.countByDeviceAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
                    device,
                    ACTIVE_RESERVATION_STATUSES,
                    endTime,
                    startTime
            );
            long available = 1L - occupied;
            if (requiredTotal > available) {
                throw new RuntimeException("Insufficient device availability");
            }
        }
    }

    private void createBookingItems(ExperimentBooking booking, List<ExperimentDeviceRequirement> requirements) {
        List<ExperimentBookingItem> items = requirements.stream().map(requirement -> {
            ExperimentBookingItem item = new ExperimentBookingItem();
            item.setBooking(booking);
            item.setDevice(requirement.getDevice());
            item.setRequiredPerSet(requirement.getRequiredQuantity());
            item.setExperimentCount(booking.getExperimentCount());
            item.setRequiredTotal(requirement.getRequiredQuantity() * booking.getExperimentCount());
            return item;
        }).toList();
        bookingItemRepository.saveAll(items);
    }

    private void createReservations(ExperimentBooking booking, DeviceReservationStatus status) {
        if (!deviceReservationRepository.findByBooking(booking).isEmpty()) {
            return;
        }

        List<DeviceReservation> reservations = bookingItemRepository.findByBooking(booking).stream()
                .map(item -> {
                    DeviceReservation reservation = new DeviceReservation();
                    reservation.setBooking(booking);
                    reservation.setDevice(item.getDevice());
                    reservation.setStartTime(booking.getStartTime());
                    reservation.setEndTime(booking.getEndTime());
                    reservation.setStatus(status);
                    return reservation;
                })
                .toList();
        deviceReservationRepository.saveAll(reservations);
    }

    private void updateReservationStatuses(ExperimentBooking booking, DeviceReservationStatus status) {
        List<DeviceReservation> reservations = deviceReservationRepository.findByBooking(booking);
        reservations.forEach(reservation -> reservation.setStatus(status));
        deviceReservationRepository.saveAll(reservations);
    }

    private String generateBookingNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss", Locale.ROOT));
        return "EXP-" + timestamp + "-" + (System.nanoTime() % 100000);
    }
}
