package uk.ac.westminster.parking.repository;

import uk.ac.westminster.parking.model.WaitlistEntry;

import java.util.List;

public interface WaitlistRepository extends CrudStore<WaitlistEntry, Long> {

    List<WaitlistEntry> findByCarParkId(Long carParkId);
}
