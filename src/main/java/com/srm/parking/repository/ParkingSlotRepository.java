package com.srm.parking.repository;

import com.srm.parking.entity.ParkingSlot;
import com.srm.parking.entity.SlotStatus;
import com.srm.parking.entity.VehicleType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {
    List<ParkingSlot> findByStatus(SlotStatus status);
    List<ParkingSlot> findByVehicleTypeAndStatus(VehicleType vehicleType, SlotStatus status);
    List<ParkingSlot> findByZoneNameContainingIgnoreCase(String zoneName);
    boolean existsBySlotCode(String slotCode);
}
