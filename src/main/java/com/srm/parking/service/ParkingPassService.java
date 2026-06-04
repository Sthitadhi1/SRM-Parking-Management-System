package com.srm.parking.service;

import com.srm.parking.dto.PassRequest;
import com.srm.parking.entity.ParkingPass;
import com.srm.parking.entity.ParkingSlot;
import com.srm.parking.entity.PassStatus;
import com.srm.parking.entity.SlotStatus;
import com.srm.parking.entity.Vehicle;
import com.srm.parking.exception.BadRequestException;
import com.srm.parking.exception.ResourceNotFoundException;
import com.srm.parking.repository.ParkingPassRepository;
import com.srm.parking.repository.ParkingSlotRepository;
import com.srm.parking.repository.VehicleRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParkingPassService {

    private final ParkingPassRepository parkingPassRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final VehicleRepository vehicleRepository;

    public ParkingPassService(
            ParkingPassRepository parkingPassRepository,
            ParkingSlotRepository parkingSlotRepository,
            VehicleRepository vehicleRepository
    ) {
        this.parkingPassRepository = parkingPassRepository;
        this.parkingSlotRepository = parkingSlotRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public List<ParkingPass> findAll() {
        return parkingPassRepository.findAll();
    }

    public List<ParkingPass> findActive() {
        return parkingPassRepository.findByStatus(PassStatus.ACTIVE);
    }

    @Transactional
    public ParkingPass issuePass(PassRequest request) {
        if (request.validTo().isBefore(request.validFrom())) {
            throw new BadRequestException("validTo cannot be before validFrom");
        }
        if (request.validTo().isBefore(LocalDate.now())) {
            throw new BadRequestException("Cannot issue a pass that already expired");
        }

        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id " + request.vehicleId()));
        ParkingSlot slot = parkingSlotRepository.findById(request.slotId())
                .orElseThrow(() -> new ResourceNotFoundException("Parking slot not found with id " + request.slotId()));

        if (!slot.getVehicleType().equals(vehicle.getVehicleType())) {
            throw new BadRequestException("Slot vehicle type does not match vehicle type");
        }
        if (!SlotStatus.AVAILABLE.equals(slot.getStatus())) {
            throw new BadRequestException("Parking slot is not available");
        }
        if (parkingPassRepository.findByVehicleIdAndStatus(vehicle.getId(), PassStatus.ACTIVE).isPresent()) {
            throw new BadRequestException("Vehicle already has an active parking pass");
        }
        if (parkingPassRepository.existsByParkingSlotIdAndStatus(slot.getId(), PassStatus.ACTIVE)) {
            throw new BadRequestException("Parking slot already has an active pass");
        }

        ParkingPass pass = new ParkingPass();
        pass.setVehicle(vehicle);
        pass.setParkingSlot(slot);
        pass.setValidFrom(request.validFrom());
        pass.setValidTo(request.validTo());
        pass.setStatus(PassStatus.ACTIVE);

        slot.setStatus(SlotStatus.OCCUPIED);
        parkingSlotRepository.save(slot);
        return parkingPassRepository.save(pass);
    }

    @Transactional
    public ParkingPass cancelPass(Long passId) {
        ParkingPass pass = parkingPassRepository.findById(passId)
                .orElseThrow(() -> new ResourceNotFoundException("Parking pass not found with id " + passId));
        pass.setStatus(PassStatus.CANCELLED);
        pass.getParkingSlot().setStatus(SlotStatus.AVAILABLE);
        return parkingPassRepository.save(pass);
    }
}
