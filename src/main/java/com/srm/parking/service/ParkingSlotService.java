package com.srm.parking.service;

import com.srm.parking.dto.ParkingSlotRequest;
import com.srm.parking.entity.ParkingSlot;
import com.srm.parking.entity.SlotStatus;
import com.srm.parking.entity.VehicleType;
import com.srm.parking.exception.BadRequestException;
import com.srm.parking.exception.ResourceNotFoundException;
import com.srm.parking.repository.ParkingSlotRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ParkingSlotService {

    private final ParkingSlotRepository parkingSlotRepository;

    public ParkingSlotService(ParkingSlotRepository parkingSlotRepository) {
        this.parkingSlotRepository = parkingSlotRepository;
    }

    public List<ParkingSlot> findAll() {
        return parkingSlotRepository.findAll();
    }

    public List<ParkingSlot> findAvailable(VehicleType vehicleType) {
        if (vehicleType == null) {
            return parkingSlotRepository.findByStatus(SlotStatus.AVAILABLE);
        }
        return parkingSlotRepository.findByVehicleTypeAndStatus(vehicleType, SlotStatus.AVAILABLE);
    }

    public ParkingSlot findById(Long id) {
        return parkingSlotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking slot not found with id " + id));
    }

    public ParkingSlot create(ParkingSlotRequest request) {
        if (parkingSlotRepository.existsBySlotCode(request.slotCode())) {
            throw new BadRequestException("Parking slot code already exists");
        }

        ParkingSlot slot = new ParkingSlot();
        slot.setSlotCode(request.slotCode().toUpperCase());
        slot.setZoneName(request.zoneName());
        slot.setVehicleType(request.vehicleType());
        slot.setStatus(request.status() == null ? SlotStatus.AVAILABLE : request.status());
        return parkingSlotRepository.save(slot);
    }
}
