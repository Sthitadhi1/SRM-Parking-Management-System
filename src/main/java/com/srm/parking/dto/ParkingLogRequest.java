package com.srm.parking.dto;

import jakarta.validation.constraints.NotNull;

public record ParkingLogRequest(@NotNull Long vehicleId) {
}
