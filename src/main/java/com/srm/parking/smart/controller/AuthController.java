package com.srm.parking.smart.controller;

import com.srm.parking.exception.BadRequestException;
import com.srm.parking.security.JwtService;
import com.srm.parking.smart.dto.AuthDtos.AuthResponse;
import com.srm.parking.smart.dto.AuthDtos.ForgotPasswordRequest;
import com.srm.parking.smart.dto.AuthDtos.LoginRequest;
import com.srm.parking.smart.dto.AuthDtos.OtpRequest;
import com.srm.parking.smart.dto.AuthDtos.OtpVerificationRequest;
import com.srm.parking.smart.dto.AuthDtos.RegisterRequest;
import com.srm.parking.smart.entity.UserAccount;
import com.srm.parking.smart.repository.UserAccountRepository;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserAccountRepository repository;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(UserAccountRepository repository, PasswordEncoder encoder,
                          AuthenticationManager authenticationManager, JwtService jwtService) {
        this.repository = repository;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        if (repository.existsByUsername(request.username()) || repository.existsByEmail(request.email())) {
            throw new BadRequestException("Username or email already exists");
        }
        UserAccount account = new UserAccount();
        account.setUsername(request.username());
        account.setEmail(request.email());
        account.setPasswordHash(encoder.encode(request.password()));
        account.setRole(request.role());
        repository.save(account);
        return response(account);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UserAccount account = repository.findByUsername(request.username()).orElseThrow();
        account.setLastLoginAt(LocalDateTime.now());
        repository.save(account);
        return response(account);
    }

    @PostMapping("/otp/request")
    public Map<String, String> requestOtp(@Valid @RequestBody OtpRequest request) {
        UserAccount account = repository.findByUsername(request.username()).orElseThrow(() -> new BadRequestException("Unknown user"));
        String otp = String.valueOf(100000 + new Random().nextInt(900000));
        account.setOtpCode(otp);
        account.setOtpExpiresAt(LocalDateTime.now().plusMinutes(10));
        repository.save(account);
        return Map.of("message", "OTP generated for demo mode", "demoOtp", otp);
    }

    @PostMapping("/otp/verify")
    public Map<String, String> verifyOtp(@Valid @RequestBody OtpVerificationRequest request) {
        UserAccount account = repository.findByUsername(request.username()).orElseThrow(() -> new BadRequestException("Unknown user"));
        if (account.getOtpCode() == null || !account.getOtpCode().equals(request.otp())
                || account.getOtpExpiresAt() == null || account.getOtpExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Invalid or expired OTP");
        }
        account.setOtpCode(null);
        account.setOtpExpiresAt(null);
        repository.save(account);
        return Map.of("message", "OTP verified");
    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return Map.of("message", "Password reset link queued for " + request.email());
    }

    private AuthResponse response(UserAccount account) {
        return new AuthResponse(jwtService.generateToken(account), account.getUsername(), account.getEmail(), account.getRole());
    }
}
