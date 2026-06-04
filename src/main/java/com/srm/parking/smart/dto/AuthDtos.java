package com.srm.parking.smart.dto;

import com.srm.parking.smart.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record RegisterRequest(@NotBlank String username, @Email String email, @NotBlank String password, @NotNull UserRole role) {}
    public record AuthResponse(String token, String username, String email, UserRole role) {}
    public record OtpRequest(@NotBlank String username) {}
    public record OtpVerificationRequest(@NotBlank String username, @NotBlank String otp) {}
    public record ForgotPasswordRequest(@Email String email) {}
}
