package com.circleup.auth.controller;

import com.circleup.auth.dto.request.LoginRequest;
import com.circleup.auth.dto.request.RefreshRequest;
import com.circleup.auth.dto.request.RegisterRequest;
import com.circleup.auth.dto.response.AuthResponse;
import com.circleup.auth.dto.response.MeResponse;
import com.circleup.auth.dto.response.MessageResponse;
import com.circleup.auth.entity.AuthUser;
import com.circleup.auth.repository.AuthUserRepository;
import com.circleup.auth.service.AuthApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthApplicationService authService;
    private final AuthUserRepository userRepository;

    public AuthController(AuthApplicationService authService, AuthUserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new account")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate using email and password")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate a refresh token")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request);
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke a refresh token")
    public MessageResponse logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request);
        return new MessageResponse("Logged out. Refresh token revoked if it was valid.");
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get the authenticated account identity")
    public MeResponse me(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        AuthUser user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated account no longer exists"));
        return new MeResponse(user.getId(), user.getEmail(), user.getDisplayName());
    }
}
