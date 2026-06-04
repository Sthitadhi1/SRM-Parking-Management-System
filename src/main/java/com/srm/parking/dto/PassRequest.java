package com.srm.parking.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record PassRequest(
        @NotNull Long vehicleId,
        @NotNull Long slotId,
        @NotNull LocalDate validFrom,
        @FutureOrPresent @NotNull LocalDate validTo
) {
}
