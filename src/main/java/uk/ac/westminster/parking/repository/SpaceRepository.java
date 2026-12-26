package uk.ac.westminster.parking.repository;

import uk.ac.westminster.parking.model.Space;

import java.util.List;

public interface SpaceRepository extends CrudStore<Space, Long> {

    List<Space> findByCarParkId(Long carParkId);
}
