package com.cardekho.controller;

import com.cardekho.dto.AuthDtos.*;
import com.cardekho.entity.User;
import com.cardekho.repository.UserRepository;
import com.cardekho.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/dealer/register")
    public AuthResponse registerDealer(@Valid @RequestBody DealerRegisterRequest request) {
        return authService.registerDealer(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails principal) {
        User user = userRepository.findByEmailIgnoreCase(principal.getUsername())
            .orElseThrow(() -> new IllegalStateException("Authenticated account no longer exists"));
        return authService.toUserResponse(user);
    }

    @PostMapping("/logout")
    public MessageResponse logout() {
        return new MessageResponse("Logout successful");
    }
}
