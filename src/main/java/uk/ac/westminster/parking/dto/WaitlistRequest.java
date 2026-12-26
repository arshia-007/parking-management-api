package uk.ac.westminster.parking.dto;

public record WaitlistRequest(Long carParkId, Long vehicleId, String preferredSpaceType) {
}
