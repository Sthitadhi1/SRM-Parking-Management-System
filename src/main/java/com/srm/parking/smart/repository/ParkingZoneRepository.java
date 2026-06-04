package com.srm.parking.smart.repository;

import com.srm.parking.smart.entity.ParkingZone;
import com.srm.parking.smart.entity.ZoneType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingZoneRepository extends JpaRepository<ParkingZone, Long> {
    Optional<ParkingZone> findByName(String name);
    List<ParkingZone> findByZoneType(ZoneType zoneType);
}
