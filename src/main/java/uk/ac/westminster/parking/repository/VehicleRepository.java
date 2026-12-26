package uk.ac.westminster.parking.repository;

import uk.ac.westminster.parking.model.Vehicle;

import java.util.Optional;

public interface VehicleRepository extends CrudStore<Vehicle, Long> {

    Optional<Vehicle> findByRegistrationPlate(String registrationPlate);
}
