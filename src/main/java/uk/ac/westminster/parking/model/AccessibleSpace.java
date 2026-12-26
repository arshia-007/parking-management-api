package uk.ac.westminster.parking.model;

/**
 * Accessible parking bay with a reduced hourly rate for badge holders.
 */
public class AccessibleSpace extends Space {

    private boolean wideBay;
    private double discountMultiplier;

    public AccessibleSpace() {
        super();
        this.discountMultiplier = 0.80;
    }

    public AccessibleSpace(Long id, Long carParkId, String spaceNumber, double hourlyRate,
                           boolean occupied, boolean wideBay, double discountMultiplier) {
        super(id, carParkId, spaceNumber, hourlyRate, occupied);
        this.wideBay = wideBay;
        this.discountMultiplier = discountMultiplier;
    }

    @Override
    public double calculateHourlyRate() {
        return roundToPence(getHourlyRate() * discountMultiplier);
    }

    @Override
    public String getSpaceType() {
        return "ACCESSIBLE";
    }

    public boolean isWideBay() {
        return wideBay;
    }

    public void setWideBay(boolean wideBay) {
        this.wideBay = wideBay;
    }

    public double getDiscountMultiplier() {
        return discountMultiplier;
    }

    public void setDiscountMultiplier(double discountMultiplier) {
        this.discountMultiplier = discountMultiplier;
    }
}
