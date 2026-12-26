package uk.ac.westminster.parking.model;

/**
 * Represents a car park facility containing multiple parking spaces.
 */
public class CarPark {

    private Long id;
    private String name;
    private String location;
    private int totalCapacity;

    public CarPark() {
    }

    public CarPark(Long id, String name, String location, int totalCapacity) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.totalCapacity = totalCapacity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getTotalCapacity() {
        return totalCapacity;
    }

    public void setTotalCapacity(int totalCapacity) {
        this.totalCapacity = totalCapacity;
    }
}
