package com.cardekho.service;

import com.cardekho.dto.AuthDtos.*;
import com.cardekho.entity.DealerProfile;
import com.cardekho.entity.Role;
import com.cardekho.entity.User;
import com.cardekho.exception.ApiExceptions;
import com.cardekho.repository.DealerProfileRepository;
import com.cardekho.repository.RoleRepository;
import com.cardekho.repository.UserRepository;
import com.cardekho.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DealerProfileRepository dealerProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository,
                       DealerProfileRepository dealerProfileRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.dealerProfileRepository = dealerProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        User user = createUser(request.fullName(), request.email(), request.phone(), request.password(), "USER");
        return new AuthResponse(jwtService.generateToken(user), toUserResponse(user));
    }

    @Transactional
    public AuthResponse registerDealer(DealerRegisterRequest request) {
        User user = createUser(request.fullName(), request.email(), request.phone(), request.password(), "DEALER");
        DealerProfile profile = new DealerProfile();
        profile.setUser(user);
        profile.setBusinessName(request.businessName());
        profile.setRegistrationNumber(request.registrationNumber());
        profile.setCity(request.city());
        profile.setAddress(request.address());
        profile.setApproved(false);
        dealerProfileRepository.save(profile);
        return new AuthResponse(jwtService.generateToken(user), toUserResponse(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email())
            .orElseThrow(() -> new ApiExceptions.UnauthorizedException("Email or password is incorrect"));
        if (!user.isEnabled() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiExceptions.UnauthorizedException("Email or password is incorrect");
        }
        return new AuthResponse(jwtService.generateToken(user), toUserResponse(user));
    }

    public UserResponse toUserResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getPhone(),
            user.getRoles().stream().map(Role::getName).sorted().toList()
        );
    }

    private User createUser(String fullName, String email, String phone, String password, String roleName) {
        if (userRepository.existsByEmailIgnoreCase(email.trim())) {
            throw new ApiExceptions.ConflictException("An account with this email already exists");
        }
        Role role = roleRepository.findByName(roleName)
            .orElseThrow(() -> new IllegalStateException(roleName + " role is not initialized"));
        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPhone(phone == null ? null : phone.trim());
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRoles(Set.of(role));
        return userRepository.save(user);
    }
}
