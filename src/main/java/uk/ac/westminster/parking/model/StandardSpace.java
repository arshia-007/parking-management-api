package uk.ac.westminster.parking.model;

/**
 * Standard parking bay charged at the base hourly rate.
 */
public class StandardSpace extends Space {

    private boolean covered;

    public StandardSpace() {
        super();
    }

    public StandardSpace(Long id, Long carParkId, String spaceNumber, double hourlyRate, boolean occupied, boolean covered) {
        super(id, carParkId, spaceNumber, hourlyRate, occupied);
        this.covered = covered;
    }

    @Override
    public double calculateHourlyRate() {
        return roundToPence(getHourlyRate());
    }

    @Override
    public String getSpaceType() {
        return "STANDARD";
    }

    public boolean isCovered() {
        return covered;
    }

    public void setCovered(boolean covered) {
        this.covered = covered;
    }
}
