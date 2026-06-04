package com.srm.parking.repository;

import com.srm.parking.entity.ParkingLog;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingLogRepository extends JpaRepository<ParkingLog, Long> {
    Optional<ParkingLog> findFirstByVehicleIdAndExitTimeIsNullOrderByEntryTimeDesc(Long vehicleId);
}
