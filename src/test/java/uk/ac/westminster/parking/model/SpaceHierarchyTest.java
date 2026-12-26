package uk.ac.westminster.parking.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SpaceHierarchyTest {

    @Test
    void standardSpaceUsesBaseHourlyRate() {
        Space space = new StandardSpace(1L, 1L, "A1", 5.00, false, true);

        assertEquals("STANDARD", space.getSpaceType());
        assertEquals(5.00, space.calculateHourlyRate());
        assertEquals(15.00, space.calculateBaseCharge(3));
    }

    @Test
    void accessibleSpaceAppliesDiscountMultiplierPolymorphically() {
        Space space = new AccessibleSpace(2L, 1L, "B1", 5.00, false, true, 0.80);

        assertEquals("ACCESSIBLE", space.getSpaceType());
        assertEquals(4.00, space.calculateHourlyRate());
        assertEquals(12.00, space.calculateBaseCharge(3));
    }

    @Test
    void evChargingSpaceAddsChargingSurchargePolymorphically() {
        Space space = new EvChargingSpace(3L, 1L, "E1", 6.00, false, 22.0, 2.50);

        assertEquals("EV_CHARGING", space.getSpaceType());
        assertEquals(8.50, space.calculateHourlyRate());
        assertEquals(17.00, space.calculateBaseCharge(2));
    }

    @Test
    void calculateBaseChargeRejectsNegativeHours() {
        Space space = new StandardSpace(1L, 1L, "A1", 5.00, false, false);

        assertThrows(IllegalArgumentException.class, () -> space.calculateBaseCharge(-1));
    }
}
