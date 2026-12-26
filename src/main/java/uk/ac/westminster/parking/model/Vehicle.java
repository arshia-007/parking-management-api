package uk.ac.westminster.parking.model;

/**
 * Represents a registered vehicle that can start parking sessions.
 */
public class Vehicle {

    private Long id;
    private String registrationPlate;
    private String ownerName;
    private String vehicleType;
    private boolean electric;

    public Vehicle() {
    }

    public Vehicle(Long id, String registrationPlate, String ownerName, String vehicleType, boolean electric) {
        this.id = id;
        this.registrationPlate = registrationPlate;
        this.ownerName = ownerName;
        this.vehicleType = vehicleType;
        this.electric = electric;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRegistrationPlate() {
        return registrationPlate;
    }

    public void setRegistrationPlate(String registrationPlate) {
        this.registrationPlate = registrationPlate;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public boolean isElectric() {
        return electric;
    }

    public void setElectric(boolean electric) {
        this.electric = electric;
    }
}
