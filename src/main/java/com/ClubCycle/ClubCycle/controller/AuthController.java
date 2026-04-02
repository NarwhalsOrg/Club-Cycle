package com.ClubCycle.ClubCycle.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ClubCycle.ClubCycle.dto.LoginRequest;
import com.ClubCycle.ClubCycle.dto.LoginResponse;
import com.ClubCycle.ClubCycle.dto.RefreshTokenRequest;
import com.ClubCycle.ClubCycle.dto.TokenResponse;
import com.ClubCycle.ClubCycle.entity.UserEntity;
import com.ClubCycle.ClubCycle.entity.UserSessionEntity;
import com.ClubCycle.ClubCycle.repositry.UserRepositry;
import com.ClubCycle.ClubCycle.repositry.UserSessionRepository;
import com.ClubCycle.ClubCycle.util.JwtUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Auth Controller", description = "Endpoints for user authentication and JWT token generation.")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepositry userRepository;
    private final UserSessionRepository sessionRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepositry userRepository, UserSessionRepository sessionRepository, 
                        JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @Operation(summary = "Login user", description = "Authenticate user and receive access + refresh tokens.")
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        Optional<UserEntity> userOpt = userRepository.findByEmail(loginRequest.getEmail());

        if (userOpt.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password"));
        }

        UserEntity user = userOpt.get();

        // Verify password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password"));
        }

        // Generate tokens
        Map<String, Object> claims = new HashMap<>();
        claims.put("email", user.getEmail());
        claims.put("username", user.getUsername());
        
        String accessToken = jwtUtil.generateAccessToken(user.getUsername(), claims);
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

        // Save session
        UserSessionEntity session = new UserSessionEntity();
        session.setUser(user);
        session.setAccessToken(accessToken);
        session.setRefreshToken(refreshToken);
        session.setCreatedAt(LocalDateTime.now());
        session.setAccessedAt(LocalDateTime.now());
        session.setExpiresAt(LocalDateTime.now().plusDays(7));
        session.setIsRevoked(false);
        sessionRepository.save(session);

        return ResponseEntity.ok(new TokenResponse(
            accessToken,
            refreshToken,
            "Bearer",
            jwtUtil.getAccessTokenExpiration() / 1000
        ));
    }

    @Operation(summary = "Refresh access token", description = "Get a new access token using refresh token.")
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody RefreshTokenRequest refreshRequest) {
        Optional<UserSessionEntity> sessionOpt = sessionRepository.findByRefreshToken(refreshRequest.getRefreshToken());

        if (sessionOpt.isEmpty() || sessionOpt.get().getIsRevoked()) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid or expired refresh token"));
        }

        UserSessionEntity session = sessionOpt.get();
        UserEntity user = session.getUser();

        // Generate new access token
        Map<String, Object> claims = new HashMap<>();
        claims.put("email", user.getEmail());
        claims.put("username", user.getUsername());
        
        String newAccessToken = jwtUtil.generateAccessToken(user.getUsername(), claims);

        // Update session
        session.setAccessToken(newAccessToken);
        session.setAccessedAt(LocalDateTime.now());
        sessionRepository.save(session);

        return ResponseEntity.ok(new TokenResponse(
            newAccessToken,
            refreshRequest.getRefreshToken(),
            "Bearer",
            jwtUtil.getAccessTokenExpiration() / 1000
        ));
    }

    @Operation(summary = "Logout user", description = "Revoke current session and refresh token.")
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@Valid @RequestBody RefreshTokenRequest refreshRequest) {
        Optional<UserSessionEntity> sessionOpt = sessionRepository.findByRefreshToken(refreshRequest.getRefreshToken());

        if (sessionOpt.isEmpty()) {
            return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
        }

        UserSessionEntity session = sessionOpt.get();
        session.setIsRevoked(true);
        sessionRepository.save(session);

        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }
}
