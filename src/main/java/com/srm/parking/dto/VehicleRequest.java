package com.srm.parking.dto;

import com.srm.parking.entity.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VehicleRequest(
        @NotBlank String registrationPlate,
        @NotNull VehicleType vehicleType,
        @NotBlank String model,
        @NotBlank String color,
        Integer spaceConsumptionSize,
        @NotNull Long studentId
) {
}
