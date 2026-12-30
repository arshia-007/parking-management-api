package uk.ac.westminster.parking.dto;

public record CarParkAvailabilityResponse(
        Long carParkId,
        int totalSpaces,
        long occupiedSpaces,
        long availableSpaces
) {
}