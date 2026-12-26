package uk.ac.westminster.parking.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Abstract parent class for all parking space types.
 * Subclasses override calculateHourlyRate() and getSpaceType() to provide polymorphic behaviour.
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = StandardSpace.class, name = "STANDARD"),
        @JsonSubTypes.Type(value = AccessibleSpace.class, name = "ACCESSIBLE"),
        @JsonSubTypes.Type(value = EvChargingSpace.class, name = "EV_CHARGING")
})
public abstract class Space {

    private Long id;
    private Long carParkId;
    private String spaceNumber;
    private double hourlyRate;
    private boolean occupied;

    protected Space() {
    }

    protected Space(Long id, Long carParkId, String spaceNumber, double hourlyRate, boolean occupied) {
        this.id = id;
        this.carParkId = carParkId;
        this.spaceNumber = spaceNumber;
        this.hourlyRate = hourlyRate;
        this.occupied = occupied;
    }

    /**
     * Returns the effective hourly rate for this specific type of space.
     */
    public abstract double calculateHourlyRate();

    /**
     * Returns the type identifier (e.g. STANDARD, ACCESSIBLE, EV_CHARGING).
     */
    public abstract String getSpaceType();

    /**
     * Computes the un-discounted base charge for the given number of hours
     * by delegating to the polymorphic calculateHourlyRate() method.
     */
    public double calculateBaseCharge(long hours) {
        if (hours < 0) {
            throw new IllegalArgumentException("Hours cannot be negative");
        }
        return roundToPence(calculateHourlyRate() * hours);
    }

    protected double roundToPence(double amount) {
        return Math.round(amount * 100.0) / 100.0;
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

    public String getSpaceNumber() {
        return spaceNumber;
    }

    public void setSpaceNumber(String spaceNumber) {
        this.spaceNumber = spaceNumber;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }
}
