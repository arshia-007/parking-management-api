package uk.ac.westminster.parking.service;

import uk.ac.westminster.parking.model.Space;

/**
 * Flat hourly pricing rule with no tier discounts.
 * Intentionally not annotated with @Component so TieredHourlyPricing is the active Spring bean;
 * kept for comparison and unit testing.
 */
public class StandardHourlyPricing implements PricingRule {

    @Override
    public double calculateCharge(Space space, long hours) {
        return space.calculateBaseCharge(hours);
    }
}
