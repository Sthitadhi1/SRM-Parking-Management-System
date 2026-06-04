package com.srm.parking.dto;

import com.srm.parking.entity.SlotStatus;
import com.srm.parking.entity.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ParkingSlotRequest(
        @NotBlank String slotCode,
        @NotBlank String zoneName,
        @NotNull VehicleType vehicleType,
        SlotStatus status
) {
}
