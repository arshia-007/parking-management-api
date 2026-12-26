package uk.ac.westminster.parking.model;

import java.time.LocalDateTime;

/**
 * Personal extension (F9): represents a vehicle waiting for an available space
 * of a preferred type in a car park.
 */
public class WaitlistEntry {

    private Long id;
    private Long carParkId;
    private Long vehicleId;
    private String preferredSpaceType;
    private LocalDateTime requestedAt;
    private boolean fulfilled;
    private Long allocatedSpaceId;

    public WaitlistEntry() {
    }

    public WaitlistEntry(Long id, Long carParkId, Long vehicleId, String preferredSpaceType,
                         LocalDateTime requestedAt, boolean fulfilled, Long allocatedSpaceId) {
        this.id = id;
        this.carParkId = carParkId;
        this.vehicleId = vehicleId;
        this.preferredSpaceType = preferredSpaceType;
        this.requestedAt = requestedAt;
        this.fulfilled = fulfilled;
        this.allocatedSpaceId = allocatedSpaceId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCarParkId() {
        return carParkId;
    }

    public void setCarParkId(Long carParkId) {
        this.carParkId = carParkId;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getPreferredSpaceType() {
        return preferredSpaceType;
    }

    public void setPreferredSpaceType(String preferredSpaceType) {
        this.preferredSpaceType = preferredSpaceType;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public boolean isFulfilled() {
        return fulfilled;
    }

    public void setFulfilled(boolean fulfilled) {
        this.fulfilled = fulfilled;
    }

    public Long getAllocatedSpaceId() {
        return allocatedSpaceId;
    }

    public void setAllocatedSpaceId(Long allocatedSpaceId) {
        this.allocatedSpaceId = allocatedSpaceId;
    }
}
