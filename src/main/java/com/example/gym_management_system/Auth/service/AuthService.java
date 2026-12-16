package com.example.gym_management_system.Auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.gym_management_system.Auth.dto.AuthResponse;
import com.example.gym_management_system.Auth.dto.ChangePasswordRequest;
import com.example.gym_management_system.Auth.dto.ForgotPasswordRequest;
import com.example.gym_management_system.Auth.dto.LoginRequest;
import com.example.gym_management_system.Auth.dto.LogoutRequest;
import com.example.gym_management_system.Auth.dto.RefreshTokenRequest;
import com.example.gym_management_system.Auth.dto.RegisterRequest;
import com.example.gym_management_system.Auth.dto.ResetPasswordRequest;
import com.example.gym_management_system.Auth.dto.TokenValidationResponse;
import com.example.gym_management_system.Auth.dto.ValidateTokenRequest;
import com.example.gym_management_system.Auth.dto.VerifyResetOtpRequest;
import com.example.gym_management_system.Auth.dto.VerifyResetOtpResponse;
import com.example.gym_management_system.Auth.entity.PasswordResetToken;
import com.example.gym_management_system.Auth.entity.RefreshToken;
import com.example.gym_management_system.Auth.jwt.JwtService;
import com.example.gym_management_system.Auth.repository.PasswordResetTokenRepository;
import com.example.gym_management_system.Auth.repository.RefreshTokenRepository;
import com.example.gym_management_system.User.Entity.User;
import com.example.gym_management_system.User.Repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final long refreshTokenExpirationMs;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final long otpExpirationMinutes;
    private final long resetTokenExpirationMinutes;
    private final int maxAttempts;

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.jwt.refresh-token-expiration-ms}") long refreshTokenExpirationMs,
            PasswordResetTokenRepository passwordResetTokenRepository,
            EmailService emailService,
            @Value("${app.password-reset.otp-expiration-minutes}") long otpExpirationMinutes,
            @Value("${app.password-reset.reset-token-expiration-minutes}") long resetTokenExpirationMinutes,
            @Value("${app.password-reset.max-attempts}") int maxAttempts) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenExpirationMs = refreshTokenExpirationMs;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.emailService = emailService;
        this.otpExpirationMinutes = otpExpirationMinutes;
        this.resetTokenExpirationMinutes = resetTokenExpirationMinutes;
        this.maxAttempts = maxAttempts;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail().toLowerCase())) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail().toLowerCase());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setActive(true);
        user.setEmailVerified(false);
        User saved = userRepository.save(user);
        return buildAuthResponse(saved);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!user.isActive()) {
            throw new IllegalArgumentException("Account is inactive");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user.getUserId(), user.getEmail());
        String refreshToken = createRefreshToken(user);
        return new AuthResponse(
                user.getUserId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                accessToken,
                refreshToken);
    }

    private String createRefreshToken(User user) {
        byte[] randomBytes = new byte[32];
        new SecureRandom().nextBytes(randomBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(sha256(rawToken));
        refreshToken.setExpiresAt(OffsetDateTime.now().plusSeconds(refreshTokenExpirationMs / 1000));
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);
        return rawToken;
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to hash refresh token", ex);
        }
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String tokenHash = sha256(request.getRefreshToken());

        RefreshToken stored = refreshTokenRepository
                .findByTokenHashAndRevokedFalse(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));

        if (stored.getExpiresAt().isBefore(OffsetDateTime.now())) {
            stored.setRevoked(true);
            stored.setRevokedAt(OffsetDateTime.now());
            throw new IllegalArgumentException("Refresh token expired");
        }

        User user = stored.getUser();
        if (!user.isActive()) {
            throw new IllegalArgumentException("Account is inactive");
        }

        // rotate: revoke old, issue new pair
        stored.setRevoked(true);
        stored.setRevokedAt(OffsetDateTime.now());

        return buildAuthResponse(user);
    }

    public TokenValidationResponse validateAccessToken(ValidateTokenRequest request) {
        String token = request.getAccessToken();
        try {
            var details = jwtService.parseTokenDetails(token);
            boolean expired = details.expiresAt().isBefore(Instant.now());
            if (expired) {
                return new TokenValidationResponse(false, true, null, null, details.expiresAt());
            }
            return new TokenValidationResponse(
                    true, false, details.userId(), details.email(), details.expiresAt());
        } catch (Exception ex) {
            return new TokenValidationResponse(false, true, null, null, null);
        }
    }

    @Transactional
    public void logout(LogoutRequest request) {
        String tokenHash = sha256(request.getRefreshToken());
        refreshTokenRepository.findByTokenHashAndRevokedFalse(tokenHash)
                .ifPresent(rt -> {
                    rt.setRevoked(true);
                    rt.setRevokedAt(OffsetDateTime.now());
                });
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request, User currentUser) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match");
        }
        if (!passwordEncoder.matches(request.getCurrentPassword(), currentUser.getPasswordHash())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }
        if (passwordEncoder.matches(request.getNewPassword(), currentUser.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from old password");
        }

        currentUser.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(currentUser);

        // optional but recommended: invalidate all refresh tokens after password change
        refreshTokenRepository.revokeAllActiveTokensForUser(currentUser.getUserId());
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail().toLowerCase();
        Optional<User> userOpt = userRepository.findByEmail(email);

        // Always succeed outwardly (do not leak whether email exists)
        if (userOpt.isEmpty()) {
            return;
        }

        User user = userOpt.get();
        if (!user.isActive()) {
            return;
        }

        passwordResetTokenRepository.invalidateAllForUser(user.getUserId());

        String otp = String.format("%06d", new SecureRandom().nextInt(1_000_000));

        PasswordResetToken token = new PasswordResetToken();
        token.setUser(user);
        token.setOtpHash(sha256(otp));
        token.setExpiresAt(OffsetDateTime.now().plusMinutes(otpExpirationMinutes));
        token.setAttempts(0);
        token.setUsed(false);
        passwordResetTokenRepository.save(token);

        emailService.sendPasswordResetOtp(user.getEmail(), user.getFirstName(), otp);
    }

    @Transactional
    public VerifyResetOtpResponse verifyResetOtp(VerifyResetOtpRequest request) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired code"));

        PasswordResetToken token = passwordResetTokenRepository
                .findFirstByUser_UserIdAndUsedFalseOrderByCreatedAtDesc(user.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired code"));

        if (token.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new IllegalArgumentException("Invalid or expired code");
        }
        if (token.getAttempts() >= maxAttempts) {
            throw new IllegalArgumentException("Too many invalid attempts. Request a new code.");
        }
        if (!sha256(request.getCode()).equals(token.getOtpHash())) {
            token.setAttempts(token.getAttempts() + 1);
            throw new IllegalArgumentException("Invalid or expired code");
        }

        String resetToken = UUID.randomUUID().toString();
        token.setResetTokenHash(sha256(resetToken));
        token.setResetTokenExpiresAt(OffsetDateTime.now().plusMinutes(resetTokenExpirationMinutes));
        passwordResetTokenRepository.save(token);

        return new VerifyResetOtpResponse(resetToken, "OTP verified successfully");
    }

    @Transactional
    public AuthResponse resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match");
        }

        User user = userRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset token"));

        PasswordResetToken token = passwordResetTokenRepository
                .findByResetTokenHashAndUsedFalse(sha256(request.getResetToken()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset token"));

        if (!token.getUser().getUserId().equals(user.getUserId())) {
            throw new IllegalArgumentException("Invalid or expired reset token");
        }
        if (token.getResetTokenExpiresAt() == null
                || token.getResetTokenExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new IllegalArgumentException("Invalid or expired reset token");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from old password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        token.setUsed(true);
        passwordResetTokenRepository.save(token);
        passwordResetTokenRepository.invalidateAllForUser(user.getUserId());

        refreshTokenRepository.revokeAllActiveTokensForUser(user.getUserId());

        return buildAuthResponse(user); // auto-login after reset
    }

}
