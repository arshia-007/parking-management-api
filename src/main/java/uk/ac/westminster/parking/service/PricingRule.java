package uk.ac.westminster.parking.service;

import uk.ac.westminster.parking.model.Space;

/**
 * Strategy interface for computing a parking session charge from a space and duration.
 * Calls Space.calculateHourlyRate() polymorphically rather than inspecting concrete subclasses.
 */
public interface PricingRule {

    double calculateCharge(Space space, long hours);
}
