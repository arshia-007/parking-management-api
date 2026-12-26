package uk.ac.westminster.parking.dto;

import java.util.Map;

public record ParkingSummaryResponse(
        long totalSessions,
        long activeSessions,
        long completedSessions,
        double totalRevenue,
        double averageSessionCharge,
        Map<String, Double> revenueBySpaceType
) {
}
