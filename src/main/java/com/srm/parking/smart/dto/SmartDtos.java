package com.srm.parking.smart.dto;

import com.srm.parking.smart.entity.EventDirection;
import com.srm.parking.smart.entity.GateType;
import com.srm.parking.smart.entity.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public final class SmartDtos {
    private SmartDtos() {}

    public record ZoneAvailability(String zoneName, String zoneType, int capacity, int occupied, int reserved,
                                   int available, long vehicleCount, double occupancyPercent, double spaceUtilization,
                                   String nextAvailableAt, boolean evEnabled, boolean facultyPriority,
                                   String nearestGate, String landmark, double latitude, double longitude) {}

    public record DashboardSummary(long totalVehicles, long totalSlots, long occupiedSlots, long activePasses,
                                   double campusOccupancyPercent, long alertsToday, String aiStatus) {}

    public record SlotRecommendationRequest(@NotNull Long vehicleId, UserRole role, String preferredZone,
                                            boolean needsEvCharging, String gate) {}

    public record SlotRecommendation(String slotCode, String zoneName, int score, String routeHint,
                                     String reason, double predictedCongestion) {}

    public record ReservationRequest(@NotNull Long vehicleId, String preferredZone, UserRole role,
                                     boolean needsEvCharging, LocalDateTime reservedFrom, LocalDateTime reservedUntil) {}

    public record GateEventRequest(@NotBlank String registrationPlate, @NotNull GateType gateType,
                                   @NotNull EventDirection direction, String verificationMode) {}

    public record AnprRequest(@NotBlank String imagePath, String detectedPlate, String confidence) {}
}
