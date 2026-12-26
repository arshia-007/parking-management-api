package uk.ac.westminster.parking.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import uk.ac.westminster.parking.model.Space;

/**
 * Variant A business rule: tiered hourly charging.
 * - First tier hours are charged at 100% of the space's polymorphic hourly rate.
 * - Second tier hours are charged at secondTierMultiplier.
 * - Remaining hours beyond the second threshold are charged at thirdTierMultiplier.
 */
@Component
public class TieredHourlyPricing implements PricingRule {

    private final long firstTierHours;
    private final long secondTierHours;
    private final double secondTierMultiplier;
    private final double thirdTierMultiplier;
    private final long minimumBillableHours;

    public TieredHourlyPricing(
            @Value("${parking.pricing.first-tier-hours:2}") long firstTierHours,
            @Value("${parking.pricing.second-tier-hours:5}") long secondTierHours,
            @Value("${parking.pricing.second-tier-multiplier:0.80}") double secondTierMultiplier,
            @Value("${parking.pricing.third-tier-multiplier:0.60}") double thirdTierMultiplier,
            @Value("${parking.pricing.minimum-billable-hours:1}") long minimumBillableHours) {
        if (firstTierHours < 0 || secondTierHours < firstTierHours) {
            throw new IllegalArgumentException("Invalid tier hour thresholds");
        }
        if (secondTierMultiplier <= 0 || thirdTierMultiplier <= 0) {
            throw new IllegalArgumentException("Tier multipliers must be positive");
        }
        this.firstTierHours = firstTierHours;
        this.secondTierHours = secondTierHours;
        this.secondTierMultiplier = secondTierMultiplier;
        this.thirdTierMultiplier = thirdTierMultiplier;
        this.minimumBillableHours = minimumBillableHours;
    }

    @Override
    public double calculateCharge(Space space, long hours) {
        if (hours < 0) {
            throw new IllegalArgumentException("Hours cannot be negative");
        }
        long billableHours = Math.max(hours, minimumBillableHours);
        double rate = space.calculateHourlyRate();

        long tier1 = Math.min(billableHours, firstTierHours);
        long tier2 = Math.max(0, Math.min(billableHours, secondTierHours) - firstTierHours);
        long tier3 = Math.max(0, billableHours - secondTierHours);

        double total = (tier1 * rate)
                + (tier2 * rate * secondTierMultiplier)
                + (tier3 * rate * thirdTierMultiplier);

        return Math.round(total * 100.0) / 100.0;
    }
}
