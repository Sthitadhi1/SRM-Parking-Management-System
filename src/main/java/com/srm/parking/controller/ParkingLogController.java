package com.srm.parking.controller;

import com.srm.parking.dto.ParkingLogRequest;
import com.srm.parking.entity.ParkingLog;
import com.srm.parking.service.ParkingLogService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/parking-logs")
public class ParkingLogController {

    private final ParkingLogService parkingLogService;

    public ParkingLogController(ParkingLogService parkingLogService) {
        this.parkingLogService = parkingLogService;
    }

    @GetMapping
    public List<ParkingLog> findAll() {
        return parkingLogService.findAll();
    }

    @PostMapping("/check-in")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingLog checkIn(@Valid @RequestBody ParkingLogRequest request) {
        return parkingLogService.checkIn(request);
    }

    @PostMapping("/check-out")
    public ParkingLog checkOut(@Valid @RequestBody ParkingLogRequest request) {
        return parkingLogService.checkOut(request);
    }
}
