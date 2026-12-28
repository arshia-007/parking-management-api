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

    @Test
    void oneHourChargesFullRate() {
        Space space = new StandardSpace(1L, 1L, "A1", 5.00, false, false);

        assertEquals(5.00, tieredRule.calculateCharge(space, 1));
    }

    @Test
    void threeHoursStartsSecondTierDiscount() {
        Space space = new StandardSpace(1L, 1L, "A1", 5.00, false, false);
        // 2*5.00 + 1*4.00 = 14.00
        assertEquals(14.00, tieredRule.calculateCharge(space, 3));
    }

    @Test
    void fiveHoursMatchesExactSecondTierBoundary() {
        Space space = new StandardSpace(1L, 1L, "A1", 5.00, false, false);
        // 2*5.00 + 3*4.00 = 22.00
        assertEquals(22.00, tieredRule.calculateCharge(space, 5));
    }

    @Test
    void tenHoursAppliesAllThreeTiers() {
        Space space = new StandardSpace(1L, 1L, "A1", 5.00, false, false);
        // 2*5.00 + 3*4.00 + 5*3.00 = 37.00
        assertEquals(37.00, tieredRule.calculateCharge(space, 10));
        assertEquals(50.00, standardRule.calculateCharge(space, 10));
    }
}
