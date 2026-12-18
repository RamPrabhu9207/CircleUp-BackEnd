package com.circleup.auth.service;

import com.circleup.auth.config.JwtProperties;
import com.circleup.auth.dto.request.LoginRequest;
import com.circleup.auth.dto.request.RefreshRequest;
import com.circleup.auth.dto.request.RegisterRequest;
import com.circleup.auth.dto.response.AuthResponse;
import com.circleup.auth.entity.AuthUser;
import com.circleup.auth.entity.RefreshToken;
import com.circleup.auth.entity.UserStatus;
import com.circleup.auth.repository.AuthUserRepository;
import com.circleup.auth.repository.RefreshTokenRepository;
import com.circleup.auth.security.JwtService;
import com.circleup.auth.security.TokenHasher;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthApplicationService {
    private final AuthUserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final TokenHasher tokenHasher;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthApplicationService(AuthUserRepository userRepository,
                                  RefreshTokenRepository refreshTokenRepository,
                                  PasswordEncoder passwordEncoder,
                                  JwtService jwtService,
                                  JwtProperties jwtProperties,
                                  TokenHasher tokenHasher) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.tokenHasher = tokenHasher;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("An account with this email already exists");
        }
        AuthUser user = userRepository.save(new AuthUser(
                email, passwordEncoder.encode(request.password()), request.displayName().trim()));
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        AuthUser user = userRepository.findByEmailIgnoreCase(normalizeEmail(request.email()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (user.getStatus() != UserStatus.ACTIVE ||
                !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        String rawToken = request.refreshToken();
        String hash = tokenHasher.sha256(rawToken);
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));

        Instant now = Instant.now();
        if (!stored.isUsable(now) || stored.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new IllegalArgumentException("Refresh token is expired or revoked");
        }

        stored.revoke(now);
        return issueTokens(stored.getUser());
    }

    @Transactional
    public void logout(RefreshRequest request) {
        String hash = tokenHasher.sha256(request.refreshToken());
        refreshTokenRepository.findByTokenHash(hash).ifPresent(token -> token.revoke(Instant.now()));
    }

    private AuthResponse issueTokens(AuthUser user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = generateRefreshToken();
        Instant refreshExpiry = Instant.now().plusSeconds(jwtProperties.refreshTokenDays() * 86400);
        refreshTokenRepository.save(new RefreshToken(user, tokenHasher.sha256(refreshToken), refreshExpiry));
        return new AuthResponse(user.getId(), user.getEmail(), user.getDisplayName(),
                accessToken, "Bearer", jwtService.accessExpiryFromNow(), refreshToken);
    }

    private String generateRefreshToken() {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(java.util.Locale.ROOT);
    }
}
