package com.srm.parking.smart.service;

import com.srm.parking.smart.dto.SmartDtos.AnprRequest;
import com.srm.parking.smart.dto.SmartDtos.GateEventRequest;
import com.srm.parking.smart.entity.GateEvent;
import com.srm.parking.smart.entity.VehicleImage;
import com.srm.parking.smart.repository.BlacklistEntryRepository;
import com.srm.parking.smart.repository.GateEventRepository;
import com.srm.parking.smart.repository.VehicleImageRepository;
import com.srm.parking.repository.VehicleRepository;
import java.util.List;
import java.util.Map;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class SecurityOperationsService {
    private final VehicleRepository vehicleRepository;
    private final BlacklistEntryRepository blacklistRepository;
    private final GateEventRepository gateEventRepository;
    private final VehicleImageRepository imageRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public SecurityOperationsService(VehicleRepository vehicleRepository, BlacklistEntryRepository blacklistRepository,
                                     GateEventRepository gateEventRepository, VehicleImageRepository imageRepository,
                                     SimpMessagingTemplate messagingTemplate) {
        this.vehicleRepository = vehicleRepository;
        this.blacklistRepository = blacklistRepository;
        this.gateEventRepository = gateEventRepository;
        this.imageRepository = imageRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public GateEvent recordGateEvent(GateEventRequest request) {
        String plate = request.registrationPlate().toUpperCase();
        boolean registered = vehicleRepository.findByRegistrationPlate(plate).isPresent();
        boolean blacklisted = blacklistRepository.findByRegistrationPlateAndActiveTrue(plate).isPresent();
        GateEvent event = new GateEvent();
        event.setRegistrationPlate(plate);
        event.setGateType(request.gateType());
        event.setDirection(request.direction());
        event.setVerificationMode(request.verificationMode() == null ? "QR/RFID/ANPR" : request.verificationMode());
        event.setAuthorized(registered && !blacklisted);
        event.setNotes(event.isAuthorized() ? "Verified smart parking vehicle" : "Unauthorized or blacklisted vehicle");
        GateEvent saved = gateEventRepository.save(event);
        messagingTemplate.convertAndSend("/topic/security/events", saved);
        return saved;
    }

    public Map<String, Object> anpr(AnprRequest request) {
        VehicleImage image = new VehicleImage();
        String detected = request.detectedPlate() == null ? "TN00SP0000" : request.detectedPlate().toUpperCase();
        image.setRegistrationPlate(detected);
        image.setImagePath(request.imagePath());
        image.setOcrConfidence(request.confidence() == null ? "0.91" : request.confidence());
        imageRepository.save(image);
        boolean authorized = vehicleRepository.findByRegistrationPlate(detected).isPresent()
                && blacklistRepository.findByRegistrationPlateAndActiveTrue(detected).isEmpty();
        return Map.of("plate", detected, "authorized", authorized, "confidence", image.getOcrConfidence(),
                "message", authorized ? "ANPR vehicle verified" : "ANPR alert: unknown vehicle");
    }

    public List<GateEvent> liveEvents() {
        return gateEventRepository.findTop50ByOrderByEventTimeDesc();
    }
}
