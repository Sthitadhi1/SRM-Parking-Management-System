package com.srm.parking.smart.repository;

import com.srm.parking.smart.entity.Reservation;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByVehicleIdOrderByReservedFromDesc(Long vehicleId);

    @Query("""
            select count(r) > 0 from Reservation r
            where r.slot.id = :slotId
              and r.status in ('CONFIRMED', 'ACTIVE')
              and r.reservedFrom < :reservedUntil
              and r.reservedUntil > :reservedFrom
            """)
    boolean hasOverlap(@Param("slotId") Long slotId,
                       @Param("reservedFrom") LocalDateTime reservedFrom,
                       @Param("reservedUntil") LocalDateTime reservedUntil);
}
