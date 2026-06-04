package com.srm.parking.controller;

import com.srm.parking.dto.PassRequest;
import com.srm.parking.entity.ParkingPass;
import com.srm.parking.service.ParkingPassService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/passes")
public class ParkingPassController {

    private final ParkingPassService parkingPassService;

    public ParkingPassController(ParkingPassService parkingPassService) {
        this.parkingPassService = parkingPassService;
    }

    @GetMapping
    public List<ParkingPass> findAll(@RequestParam(defaultValue = "false") boolean activeOnly) {
        if (activeOnly) {
            return parkingPassService.findActive();
        }
        return parkingPassService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingPass issuePass(@Valid @RequestBody PassRequest request) {
        return parkingPassService.issuePass(request);
    }

    @PatchMapping("/{id}/cancel")
    public ParkingPass cancel(@PathVariable Long id) {
        return parkingPassService.cancelPass(id);
    }
}
