package com.srm.parking.repository;

import com.srm.parking.entity.Vehicle;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    Optional<Vehicle> findByRegistrationPlate(String registrationPlate);
    List<Vehicle> findByStudentId(Long studentId);
    boolean existsByRegistrationPlate(String registrationPlate);
}
