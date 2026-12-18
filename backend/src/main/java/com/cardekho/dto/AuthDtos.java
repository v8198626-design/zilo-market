package com.cardekho.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public class AuthDtos {
    public record RegisterRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 180) String email,
        @Size(max = 20) String phone,
        @NotBlank @Size(min = 8, max = 72) String password
    ) {}

    public record DealerRegisterRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 180) String email,
        @Size(max = 20) String phone,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotBlank @Size(max = 160) String businessName,
        @Size(max = 80) String registrationNumber,
        @NotBlank @Size(max = 80) String city,
        @Size(max = 255) String address
    ) {}

    public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
    ) {}

    public record AuthResponse(
        String token,
        UserResponse user
    ) {}

    public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        List<String> roles
    ) {}

    public record MessageResponse(String message) {}
}
