package com.srm.parking.smart.controller;

import com.srm.parking.smart.dto.SmartDtos.DashboardSummary;
import com.srm.parking.smart.dto.SmartDtos.ReservationRequest;
import com.srm.parking.smart.dto.SmartDtos.SlotRecommendation;
import com.srm.parking.smart.dto.SmartDtos.SlotRecommendationRequest;
import com.srm.parking.smart.dto.SmartDtos.ZoneAvailability;
import com.srm.parking.smart.entity.AiPrediction;
import com.srm.parking.smart.entity.Reservation;
import com.srm.parking.smart.service.SmartParkingService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/smart-campus")
public class SmartCampusController {
    private final SmartParkingService smartParkingService;

    public SmartCampusController(SmartParkingService smartParkingService) {
        this.smartParkingService = smartParkingService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN','SECURITY','PROFESSOR')")
    public DashboardSummary dashboard() {
        return smartParkingService.dashboard();
    }

    @GetMapping("/zones/availability")
    public List<ZoneAvailability> availability() {
        return smartParkingService.availability();
    }

    @PostMapping("/ai/recommend-slot")
    @PreAuthorize("hasAnyRole('ADMIN','STUDENT','PROFESSOR','VISITOR')")
    public SlotRecommendation recommend(@Valid @RequestBody SlotRecommendationRequest request) {
        return smartParkingService.recommend(request);
    }

    @GetMapping("/ai/predictions")
    public List<AiPrediction> predictions() {
        return smartParkingService.predictions();
    }

    @PostMapping("/reservations")
    @PreAuthorize("hasAnyRole('ADMIN','STUDENT','PROFESSOR','VISITOR')")
    public Reservation reserve(@Valid @RequestBody ReservationRequest request) {
        return smartParkingService.reserve(request);
    }
}
