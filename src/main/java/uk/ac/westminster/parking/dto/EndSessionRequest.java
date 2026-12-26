package uk.ac.westminster.parking.dto;

import java.time.LocalDateTime;

public record EndSessionRequest(LocalDateTime endTime) {
}
