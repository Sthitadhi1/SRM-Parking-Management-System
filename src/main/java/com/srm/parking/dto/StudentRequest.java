package com.srm.parking.dto;

import com.srm.parking.entity.Department;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StudentRequest(
        @NotBlank String registrationNumber,
        @NotBlank String name,
        @Email @NotBlank String email,
        @NotBlank String phone,
        @NotNull Department department,
        @NotNull @Min(1) @Max(5) Integer yearOfStudy
) {
}
