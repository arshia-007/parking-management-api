package uk.ac.westminster.parking.service;

import org.springframework.stereotype.Service;
import uk.ac.westminster.parking.dto.ParkingSummaryResponse;
import uk.ac.westminster.parking.exception.BadRequestException;
import uk.ac.westminster.parking.exception.ConflictException;
import uk.ac.westminster.parking.exception.NotFoundException;
import uk.ac.westminster.parking.model.ParkingSession;
import uk.ac.westminster.parking.model.Space;
import uk.ac.westminster.parking.model.Vehicle;
import uk.ac.westminster.parking.repository.ParkingSessionRepository;
import uk.ac.westminster.parking.repository.SpaceRepository;
import uk.ac.westminster.parking.repository.VehicleRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ParkingSessionService {

    private final ParkingSessionRepository sessionRepository;
    private final SpaceRepository spaceRepository;
    private final VehicleRepository vehicleRepository;
    private final PricingRule pricingRule;

    public ParkingSessionService(ParkingSessionRepository sessionRepository,
                                 SpaceRepository spaceRepository,
                                 VehicleRepository vehicleRepository,
                                 PricingRule pricingRule) {
        this.sessionRepository = sessionRepository;
        this.spaceRepository = spaceRepository;
        this.vehicleRepository = vehicleRepository;
        this.pricingRule = pricingRule;
    }

    public List<ParkingSession> findAll(Boolean active) {
        return sessionRepository.findAll().stream()
                .filter(session -> active == null || session.isActive() == active)
                .toList();
    }

    public ParkingSession findById(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("ParkingSession " + id + " not found"));
    }

    /**
     * Key business operation (start): enforces that neither the space nor the vehicle
     * is currently involved in an active session.
     */
    public ParkingSession startSession(Long spaceId, Long vehicleId, LocalDateTime startTime) {
        if (spaceId == null || vehicleId == null) {
            throw new BadRequestException("spaceId and vehicleId are required");
        }
        if (startTime == null) {
            throw new BadRequestException("startTime is required");
        }

        Space space = spaceRepository.findById(spaceId)
                .orElseThrow(() -> new NotFoundException("Space " + spaceId + " not found"));
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new NotFoundException("Vehicle " + vehicleId + " not found"));

        // Rule 1: A space in use cannot start a new session
        if (space.isOccupied() || sessionRepository.findActiveBySpaceId(spaceId).isPresent()) {
            throw new ConflictException("Space " + spaceId + " is currently occupied");
        }

        // Rule 2: A vehicle cannot have two active sessions
        if (sessionRepository.findActiveByVehicleId(vehicleId).isPresent()) {
            throw new ConflictException("Vehicle " + vehicle.getRegistrationPlate() + " already has an active session");
        }

        space.setOccupied(true);
        spaceRepository.save(space);

        ParkingSession session = new ParkingSession(null, spaceId, vehicleId, startTime, null, 0, 0.0, 0.0, true);
        return sessionRepository.save(session);
    }

    /**
     * Key business operation (end): validates timing, computes polymorphic base charge
     * and applies the injected PricingRule (Variant A: tiered hourly charging).
     */
    public ParkingSession endSession(Long sessionId, LocalDateTime endTime) {
        if (endTime == null) {
            throw new BadRequestException("endTime is required");
        }

        ParkingSession session = findById(sessionId);
        if (!session.isActive()) {
            throw new ConflictException("ParkingSession " + sessionId + " has already ended");
        }
        if (!endTime.isAfter(session.getStartTime())) {
            throw new BadRequestException("endTime must be after startTime");
        }

        Space space = spaceRepository.findById(session.getSpaceId())
                .orElseThrow(() -> new NotFoundException("Space " + session.getSpaceId() + " not found"));

        long billableHours = calculateBillableHours(session.getStartTime(), endTime);
        double baseCharge = space.calculateBaseCharge(billableHours);
        double totalCharge = pricingRule.calculateCharge(space, billableHours);

        session.setEndTime(endTime);
        session.setBillableHours(billableHours);
        session.setBaseCharge(baseCharge);
        session.setTotalCharge(totalCharge);
        session.setActive(false);

        space.setOccupied(false);
        spaceRepository.save(space);

        return sessionRepository.save(session);
    }

    public void deleteById(Long id) {
        ParkingSession session = findById(id);
        if (session.isActive()) {
            spaceRepository.findById(session.getSpaceId()).ifPresent(space -> {
                space.setOccupied(false);
                spaceRepository.save(space);
            });
        }
        sessionRepository.deleteById(id);
    }

    /**
     * Summary endpoint (F8): aggregates session counts and revenue using the Java Streams API.
     */
    public ParkingSummaryResponse getSummary() {
        List<ParkingSession> all = sessionRepository.findAll();
        List<ParkingSession> completed = all.stream()
                .filter(session -> !session.isActive())
                .toList();

        long activeCount = all.stream().filter(ParkingSession::isActive).count();
        double totalRevenue = round(completed.stream()
                .mapToDouble(ParkingSession::getTotalCharge)
                .sum());
        double averageCharge = completed.isEmpty() ? 0.0 : round(totalRevenue / completed.size());

        Map<Long, String> spaceTypes = spaceRepository.findAll().stream()
                .collect(Collectors.toMap(Space::getId, Space::getSpaceType));

        Map<String, Double> revenueByType = completed.stream()
                .collect(Collectors.groupingBy(
                        session -> spaceTypes.getOrDefault(session.getSpaceId(), "UNKNOWN"),
                        Collectors.collectingAndThen(
                                Collectors.summingDouble(ParkingSession::getTotalCharge),
                                this::round
                        )
                ));

        return new ParkingSummaryResponse(
                all.size(),
                activeCount,
                completed.size(),
                totalRevenue,
                averageCharge,
                revenueByType
        );
    }

    private long calculateBillableHours(LocalDateTime startTime, LocalDateTime endTime) {
        long minutes = Duration.between(startTime, endTime).toMinutes();
        return Math.max(1L, (minutes + 59) / 60);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
