package com.srm.parking.controller;

import com.srm.parking.dto.ParkingSlotRequest;
import com.srm.parking.entity.ParkingSlot;
import com.srm.parking.entity.VehicleType;
import com.srm.parking.service.ParkingSlotService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/slots")
public class ParkingSlotController {

    private final ParkingSlotService parkingSlotService;

    public ParkingSlotController(ParkingSlotService parkingSlotService) {
        this.parkingSlotService = parkingSlotService;
    }

    @GetMapping
    public List<ParkingSlot> findAll() {
        return parkingSlotService.findAll();
    }

    @GetMapping("/available")
    public List<ParkingSlot> findAvailable(@RequestParam(required = false) VehicleType vehicleType) {
        return parkingSlotService.findAvailable(vehicleType);
    }

    @GetMapping("/{id}")
    public ParkingSlot findById(@PathVariable Long id) {
        return parkingSlotService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingSlot create(@Valid @RequestBody ParkingSlotRequest request) {
        return parkingSlotService.create(request);
    }
}
