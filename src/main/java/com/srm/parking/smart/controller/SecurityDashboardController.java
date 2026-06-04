package com.srm.parking.smart.controller;

import com.srm.parking.smart.dto.SmartDtos.AnprRequest;
import com.srm.parking.smart.dto.SmartDtos.GateEventRequest;
import com.srm.parking.smart.entity.GateEvent;
import com.srm.parking.smart.service.SecurityOperationsService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/security")
public class SecurityDashboardController {
    private final SecurityOperationsService securityOperationsService;

    public SecurityDashboardController(SecurityOperationsService securityOperationsService) {
        this.securityOperationsService = securityOperationsService;
    }

    @GetMapping("/events/live")
    @PreAuthorize("hasAnyRole('ADMIN','SECURITY')")
    public List<GateEvent> liveEvents() {
        return securityOperationsService.liveEvents();
    }

    @PostMapping("/gate-event")
    @PreAuthorize("hasAnyRole('ADMIN','SECURITY')")
    public GateEvent gateEvent(@Valid @RequestBody GateEventRequest request) {
        return securityOperationsService.recordGateEvent(request);
    }

    @PostMapping("/anpr")
    @PreAuthorize("hasAnyRole('ADMIN','SECURITY')")
    public Map<String, Object> anpr(@Valid @RequestBody AnprRequest request) {
        return securityOperationsService.anpr(request);
    }
}
