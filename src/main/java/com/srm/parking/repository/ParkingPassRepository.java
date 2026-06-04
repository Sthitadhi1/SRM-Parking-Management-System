package com.srm.parking.repository;

import com.srm.parking.entity.ParkingPass;
import com.srm.parking.entity.PassStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingPassRepository extends JpaRepository<ParkingPass, Long> {
    List<ParkingPass> findByStatus(PassStatus status);
    Optional<ParkingPass> findByVehicleIdAndStatus(Long vehicleId, PassStatus status);
    boolean existsByParkingSlotIdAndStatus(Long parkingSlotId, PassStatus status);
}
