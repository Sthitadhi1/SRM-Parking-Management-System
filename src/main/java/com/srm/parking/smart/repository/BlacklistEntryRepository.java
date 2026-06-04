package com.srm.parking.smart.repository;

import com.srm.parking.smart.entity.BlacklistEntry;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlacklistEntryRepository extends JpaRepository<BlacklistEntry, Long> {
    Optional<BlacklistEntry> findByRegistrationPlateAndActiveTrue(String registrationPlate);
}
