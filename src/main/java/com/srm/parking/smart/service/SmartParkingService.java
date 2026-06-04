package com.srm.parking.smart.service;

import com.srm.parking.entity.ParkingSlot;
import com.srm.parking.entity.SlotStatus;
import com.srm.parking.entity.Vehicle;
import com.srm.parking.exception.BadRequestException;
import com.srm.parking.exception.ResourceNotFoundException;
import com.srm.parking.repository.ParkingPassRepository;
import com.srm.parking.repository.ParkingSlotRepository;
import com.srm.parking.repository.VehicleRepository;
import com.srm.parking.smart.dto.SmartDtos.DashboardSummary;
import com.srm.parking.smart.dto.SmartDtos.ReservationRequest;
import com.srm.parking.smart.dto.SmartDtos.SlotRecommendation;
import com.srm.parking.smart.dto.SmartDtos.SlotRecommendationRequest;
import com.srm.parking.smart.dto.SmartDtos.ZoneAvailability;
import com.srm.parking.smart.entity.AiPrediction;
import com.srm.parking.smart.entity.ParkingZone;
import com.srm.parking.smart.entity.Reservation;
import com.srm.parking.smart.entity.UserRole;
import com.srm.parking.smart.repository.AiPredictionRepository;
import com.srm.parking.smart.repository.GateEventRepository;
import com.srm.parking.smart.repository.ParkingZoneRepository;
import com.srm.parking.smart.repository.ReservationRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SmartParkingService {
    private final ParkingZoneRepository zoneRepository;
    private final ParkingSlotRepository slotRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingPassRepository passRepository;
    private final ReservationRepository reservationRepository;
    private final AiPredictionRepository aiPredictionRepository;
    private final GateEventRepository gateEventRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public SmartParkingService(ParkingZoneRepository zoneRepository, ParkingSlotRepository slotRepository,
                               VehicleRepository vehicleRepository, ParkingPassRepository passRepository,
                               ReservationRepository reservationRepository, AiPredictionRepository aiPredictionRepository,
                               GateEventRepository gateEventRepository, SimpMessagingTemplate messagingTemplate) {
        this.zoneRepository = zoneRepository;
        this.slotRepository = slotRepository;
        this.vehicleRepository = vehicleRepository;
        this.passRepository = passRepository;
        this.reservationRepository = reservationRepository;
        this.aiPredictionRepository = aiPredictionRepository;
        this.gateEventRepository = gateEventRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public List<ZoneAvailability> availability() {
        return zoneRepository.findAll().stream().map(zone -> {
            List<ParkingSlot> zoneSlots = slotRepository.findByZoneNameContainingIgnoreCase(zone.getName());
            long occupiedSlots = zoneSlots.stream()
                    .filter(slot -> slot.getStatus() == SlotStatus.OCCUPIED || slot.getStatus() == SlotStatus.EV_CHARGING)
                    .count();
            long reservedSlots = zoneSlots.stream()
                    .filter(slot -> slot.getStatus() == SlotStatus.RESERVED)
                    .count();
            int occupied = Math.max(zone.getOccupied(), (int) occupiedSlots);
            int reserved = (int) reservedSlots;
            int available = Math.max(zone.getCapacity() - occupied - reserved, 0);
            long vehicleCount = occupiedSlots + reservedSlots;
            double percent = zone.getCapacity() == 0 ? 0 : ((occupied + reserved) * 100.0 / zone.getCapacity());
            double utilization = zone.getCapacity() == 0 ? 0 : Math.min(100, ((occupied * 2.0 + reserved) * 100.0) / (zone.getCapacity() * 2.0));
            String nextAvailableAt = available > 0 ? "Now" : LocalDateTime.now().plusMinutes(45).toLocalTime().withSecond(0).withNano(0).toString();
            return new ZoneAvailability(zone.getName(), zone.getZoneType().name(), zone.getCapacity(), occupied,
                    reserved, available, vehicleCount, Math.round(percent * 10.0) / 10.0,
                    Math.round(utilization * 10.0) / 10.0, nextAvailableAt, zone.isEvEnabled(), zone.isFacultyPriority(),
                    zone.getNearestGate(), zone.getLandmark(), zone.getLatitude(), zone.getLongitude());
        }).toList();
    }

    public DashboardSummary dashboard() {
        long totalSlots = slotRepository.count();
        long occupied = slotRepository.findByStatus(SlotStatus.OCCUPIED).size();
        double occupancy = totalSlots == 0 ? 0 : occupied * 100.0 / totalSlots;
        return new DashboardSummary(
                vehicleRepository.count(),
                totalSlots,
                occupied,
                passRepository.count(),
                Math.round(occupancy * 10.0) / 10.0,
                gateEventRepository.findTop50ByOrderByEventTimeDesc().stream().filter(e -> !e.isAuthorized()).count(),
                "AI_ENGINE_READY");
    }

    public SlotRecommendation recommend(SlotRecommendationRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id " + request.vehicleId()));
        List<ParkingSlot> candidates = slotRepository.findByVehicleTypeAndStatus(vehicle.getVehicleType(), SlotStatus.AVAILABLE);
        if (request.preferredZone() != null && !request.preferredZone().isBlank()) {
            List<ParkingSlot> preferred = candidates.stream()
                    .filter(slot -> slot.getZoneName().toLowerCase().contains(request.preferredZone().toLowerCase()))
                    .toList();
            if (!preferred.isEmpty()) {
                candidates = preferred;
            }
        }
        ParkingSlot best = candidates.stream()
                .min(Comparator.comparing(slot -> scorePenalty(slot, request.role(), request.needsEvCharging())))
                .orElseThrow(() -> new BadRequestException("No suitable smart parking slot is available now"));
        int score = Math.max(60, 98 - scorePenalty(best, request.role(), request.needsEvCharging()));
        return new SlotRecommendation(best.getSlotCode(), best.getZoneName(), score,
                routeHint(best.getZoneName(), request.gate()),
                reason(best.getZoneName(), request.role(), request.needsEvCharging()),
                predictedCongestion(best.getZoneName()));
    }

    @Transactional
    public Reservation reserve(ReservationRequest request) {
        SlotRecommendation recommendation = recommend(new SlotRecommendationRequest(
                request.vehicleId(), request.role(), request.preferredZone(), request.needsEvCharging(), null));
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId()).orElseThrow();
        ParkingSlot slot = slotRepository.findAll().stream()
                .filter(s -> s.getSlotCode().equals(recommendation.slotCode()))
                .findFirst().orElseThrow();
        LocalDateTime reservedFrom = request.reservedFrom() == null ? LocalDateTime.now() : request.reservedFrom();
        LocalDateTime reservedUntil = request.reservedUntil() == null ? LocalDateTime.now().plusHours(4) : request.reservedUntil();
        if (!reservedUntil.isAfter(reservedFrom)) {
            throw new BadRequestException("Reservation end time must be after start time");
        }
        if (reservationRepository.hasOverlap(slot.getId(), reservedFrom, reservedUntil)) {
            throw new BadRequestException("Selected slot already has an overlapping reservation");
        }
        slot.setStatus(request.needsEvCharging() ? SlotStatus.EV_CHARGING : SlotStatus.RESERVED);
        Reservation reservation = new Reservation();
        reservation.setVehicle(vehicle);
        reservation.setSlot(slot);
        reservation.setReservedForRole(request.role() == null ? UserRole.STUDENT : request.role());
        reservation.setReservedFrom(reservedFrom);
        reservation.setReservedUntil(reservedUntil);
        reservation.setQrPayload("SMART-PARK|" + vehicle.getRegistrationPlate() + "|" + slot.getSlotCode() + "|" + System.currentTimeMillis());
        slotRepository.save(slot);
        Reservation saved = reservationRepository.save(reservation);
        messagingTemplate.convertAndSend("/topic/parking/availability", availability());
        messagingTemplate.convertAndSend("/topic/parking/slots", slotRepository.findAll());
        return saved;
    }

    public List<AiPrediction> predictions() {
        List<AiPrediction> predictions = aiPredictionRepository.findTop20ByOrderByPredictionTimeDesc();
        if (!predictions.isEmpty()) {
            return predictions;
        }
        return availability().stream().map(zone -> {
            AiPrediction prediction = new AiPrediction();
            prediction.setZoneName(zone.zoneName());
            prediction.setPredictionTime(LocalDateTime.now().plusHours(1));
            prediction.setPredictedOccupancyPercent(Math.min(99, zone.occupancyPercent() + 12));
            prediction.setCongestionScore(Math.min(1.0, zone.occupancyPercent() / 100.0 + 0.15));
            prediction.setPeakWindow("08:00-10:00 / 16:30-18:30");
            prediction.setRecommendation(zone.available() < 10 ? "Route new bookings to the nearest lower-density zone" : "Normal allocation");
            return prediction;
        }).toList();
    }

    private int scorePenalty(ParkingSlot slot, UserRole role, boolean needsEv) {
        String zone = slot.getZoneName().toLowerCase();
        int penalty = 0;
        if (role == UserRole.PROFESSOR && !zone.contains("faculty")) penalty += 10;
        if (role == UserRole.VISITOR && !zone.contains("visitor")) penalty += 12;
        if (needsEv && !zone.contains("ev")) penalty += 25;
        if (zone.contains("zone c")) penalty += 2;
        return penalty;
    }

    private double predictedCongestion(String zoneName) {
        return predictions().stream()
                .filter(p -> p.getZoneName().equalsIgnoreCase(zoneName))
                .findFirst()
                .map(AiPrediction::getCongestionScore)
                .orElse(0.42);
    }

    private String routeHint(String zone, String gate) {
        String entry = gate == null || gate.isBlank() ? "Entry Lane" : gate;
        return entry + " -> " + zone + " using lowest-congestion lane";
    }

    private String reason(String zone, UserRole role, boolean needsEv) {
        if (needsEv) return "EV-aware allocation with charger proximity";
        if (role == UserRole.PROFESSOR) return "Priority routing for professor reserved access";
        return "Nearest compatible zone with low predicted congestion";
    }
}
