package uk.ac.westminster.parking.dto;

import java.time.LocalDateTime;

public record StartSessionRequest(Long spaceId, Long vehicleId, LocalDateTime startTime) {
}
