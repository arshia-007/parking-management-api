package uk.ac.westminster.parking.model;

import java.time.LocalDateTime;

/**
 * Records a parking session linking a vehicle to a space across a time interval.
 */
public class ParkingSession {

    private Long id;
    private Long spaceId;
    private Long vehicleId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private long billableHours;
    private double baseCharge;
    private double totalCharge;
    private boolean active;

    public ParkingSession() {
    }

    public ParkingSession(Long id, Long spaceId, Long vehicleId, LocalDateTime startTime,
                          LocalDateTime endTime, long billableHours, double baseCharge,
                          double totalCharge, boolean active) {
        this.id = id;
        this.spaceId = spaceId;
        this.vehicleId = vehicleId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.billableHours = billableHours;
        this.baseCharge = baseCharge;
        this.totalCharge = totalCharge;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSpaceId() {
        return spaceId;
    }

    public void setSpaceId(Long spaceId) {
        this.spaceId = spaceId;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public long getBillableHours() {
        return billableHours;
    }

    public void setBillableHours(long billableHours) {
        this.billableHours = billableHours;
    }

    public double getBaseCharge() {
        return baseCharge;
    }

    public void setBaseCharge(double baseCharge) {
        this.baseCharge = baseCharge;
    }

    public double getTotalCharge() {
        return totalCharge;
    }

    public void setTotalCharge(double totalCharge) {
        this.totalCharge = totalCharge;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
