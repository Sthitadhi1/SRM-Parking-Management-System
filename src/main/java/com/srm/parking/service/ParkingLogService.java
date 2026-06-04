package com.srm.parking.service;

import com.srm.parking.dto.ParkingLogRequest;
import com.srm.parking.entity.ParkingLog;
import com.srm.parking.entity.ParkingPass;
import com.srm.parking.entity.PassStatus;
import com.srm.parking.entity.Vehicle;
import com.srm.parking.exception.BadRequestException;
import com.srm.parking.exception.ResourceNotFoundException;
import com.srm.parking.repository.ParkingLogRepository;
import com.srm.parking.repository.ParkingPassRepository;
import com.srm.parking.repository.VehicleRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParkingLogService {

    private final ParkingLogRepository parkingLogRepository;
    private final ParkingPassRepository parkingPassRepository;
    private final VehicleRepository vehicleRepository;

    public ParkingLogService(
            ParkingLogRepository parkingLogRepository,
            ParkingPassRepository parkingPassRepository,
            VehicleRepository vehicleRepository
    ) {
        this.parkingLogRepository = parkingLogRepository;
        this.parkingPassRepository = parkingPassRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public List<ParkingLog> findAll() {
        return parkingLogRepository.findAll();
    }

    @Transactional
    public ParkingLog checkIn(ParkingLogRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id " + request.vehicleId()));
        ParkingPass pass = parkingPassRepository.findByVehicleIdAndStatus(vehicle.getId(), PassStatus.ACTIVE)
                .orElseThrow(() -> new BadRequestException("Vehicle does not have an active parking pass"));

        LocalDate today = LocalDate.now();
        if (today.isBefore(pass.getValidFrom()) || today.isAfter(pass.getValidTo())) {
            throw new BadRequestException("Vehicle parking pass is not valid today");
        }
        if (parkingLogRepository.findFirstByVehicleIdAndExitTimeIsNullOrderByEntryTimeDesc(vehicle.getId()).isPresent()) {
            throw new BadRequestException("Vehicle is already checked in");
        }

        ParkingLog log = new ParkingLog();
        log.setVehicle(vehicle);
        log.setParkingSlot(pass.getParkingSlot());
        log.setEntryTime(LocalDateTime.now());
        return parkingLogRepository.save(log);
    }

    @Transactional
    public ParkingLog checkOut(ParkingLogRequest request) {
        ParkingLog log = parkingLogRepository.findFirstByVehicleIdAndExitTimeIsNullOrderByEntryTimeDesc(request.vehicleId())
                .orElseThrow(() -> new BadRequestException("No active parking entry found for this vehicle"));
        log.setExitTime(LocalDateTime.now());
        return parkingLogRepository.save(log);
    }
}
