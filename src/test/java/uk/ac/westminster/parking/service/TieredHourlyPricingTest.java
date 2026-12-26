package uk.ac.westminster.parking.service;

import org.junit.jupiter.api.Test;
import uk.ac.westminster.parking.model.AccessibleSpace;
import uk.ac.westminster.parking.model.EvChargingSpace;
import uk.ac.westminster.parking.model.Space;
import uk.ac.westminster.parking.model.StandardSpace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TieredHourlyPricingTest {

    private final PricingRule tieredRule = new TieredHourlyPricing(2, 5, 0.80, 0.60, 1);
    private final PricingRule standardRule = new StandardHourlyPricing();

    @Test
    void tierOneChargesFullRate() {
        Space space = new StandardSpace(1L, 1L, "A1", 5.00, false, true);

        assertEquals(10.00, tieredRule.calculateCharge(space, 2));
        assertEquals(10.00, standardRule.calculateCharge(space, 2));
    }

    @Test
    void tierTwoAppliesDiscountAfterFirstThreshold() {
        Space space = new AccessibleSpace(2L, 1L, "B1", 5.00, false, true, 0.80);
        // effective rate = 4.00 -> 2*4.00 + 2*4.00*0.80 = 8.00 + 6.40 = 14.40
        assertEquals(14.40, tieredRule.calculateCharge(space, 4));
        assertEquals(16.00, standardRule.calculateCharge(space, 4));
    }

    @Test
    void tierThreeAppliesExtendedDiscountAcrossAllTiers() {
        Space space = new EvChargingSpace(3L, 1L, "E1", 6.50, false, 7.4, 1.50);
        // effective rate = 8.00 -> 2*8 + 3*6.4 + 1*4.8 = 16.00 + 19.20 + 4.80 = 40.00
        assertEquals(40.00, tieredRule.calculateCharge(space, 6));
        assertEquals(48.00, standardRule.calculateCharge(space, 6));
    }

    @Test
    void zeroHoursUsesMinimumBillableHours() {
        Space space = new StandardSpace(1L, 1L, "A1", 5.00, false, false);

        assertEquals(5.00, tieredRule.calculateCharge(space, 0));
    }

    @Test
    void negativeHoursThrowsException() {
        Space space = new StandardSpace(1L, 1L, "A1", 5.00, false, false);

        assertThrows(IllegalArgumentException.class, () -> tieredRule.calculateCharge(space, -2));
    }
}
