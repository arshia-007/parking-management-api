package uk.ac.westminster.parking.model;

/**
 * Electric vehicle charging bay that adds an hourly charging surcharge to the base rate.
 */
public class EvChargingSpace extends Space {

    private double chargerPowerKw;
    private double chargingFeePerHour;

    public EvChargingSpace() {
        super();
    }

    public EvChargingSpace(Long id, Long carParkId, String spaceNumber, double hourlyRate,
                           boolean occupied, double chargerPowerKw, double chargingFeePerHour) {
        super(id, carParkId, spaceNumber, hourlyRate, occupied);
        this.chargerPowerKw = chargerPowerKw;
        this.chargingFeePerHour = chargingFeePerHour;
    }

    @Override
    public double calculateHourlyRate() {
        return roundToPence(getHourlyRate() + chargingFeePerHour);
    }

    @Override
    public String getSpaceType() {
        return "EV_CHARGING";
    }

    public double getChargerPowerKw() {
        return chargerPowerKw;
    }

    public void setChargerPowerKw(double chargerPowerKw) {
        this.chargerPowerKw = chargerPowerKw;
    }

    public double getChargingFeePerHour() {
        return chargingFeePerHour;
    }

    public void setChargingFeePerHour(double chargingFeePerHour) {
        this.chargingFeePerHour = chargingFeePerHour;
    }
}
