package com.example.gym_management_system.Auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.gym_management_system.Auth.dto.AcceptInviteRequest;
import com.example.gym_management_system.Auth.dto.AuthResponse;
import com.example.gym_management_system.Auth.dto.ChangePasswordRequest;
import com.example.gym_management_system.Auth.dto.ForgotPasswordRequest;
import com.example.gym_management_system.Auth.dto.LoginRequest;
import com.example.gym_management_system.Auth.dto.LogoutRequest;
import com.example.gym_management_system.Auth.dto.OnboardUserResponse;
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
import com.example.gym_management_system.Common.enums.GymRoles;
import com.example.gym_management_system.Common.enums.GymStatus;
import com.example.gym_management_system.Common.enums.UserStatus;
import com.example.gym_management_system.Common.service.AuthorizationService;
import com.example.gym_management_system.Gym.entity.Gym;
import com.example.gym_management_system.Gym.entity.GymUser;
import com.example.gym_management_system.Gym.repository.GymRepository;
import com.example.gym_management_system.Gym.repository.GymUserRepository;
import com.example.gym_management_system.User.Entity.User;
import com.example.gym_management_system.User.Repository.UserRepository;
import com.example.gym_management_system.Vendor.entity.Invite;
import com.example.gym_management_system.Vendor.service.InviteService;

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
    private final AuthorizationService authorizationService;
    private final GymUserRepository gymUserRepository;
    private final GymRepository gymRepository;
    private final InviteService inviteService;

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
            @Value("${app.password-reset.max-attempts}") int maxAttempts,
            AuthorizationService authorizationService,
            GymUserRepository gymUserRepository,
            GymRepository gymRepository,
            InviteService inviteService) {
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
        this.authorizationService = authorizationService;
        this.gymUserRepository = gymUserRepository;
        this.gymRepository = gymRepository;
        this.inviteService = inviteService;
    }

    @Transactional
    public OnboardUserResponse register(RegisterRequest request, User currentUser) {
        if (currentUser.isVendor()) {
            throw new IllegalArgumentException(
                    "Vendors cannot onboard gym users via register; use vendor APIs");
        }

        GymRoles callerRole = authorizationService.requireGymMembership(currentUser);
        authorizationService.assertCanOnboard(callerRole, request.getRole());

        UUID gymId = currentUser.getGymId();
        if (gymId == null) {
            throw new IllegalArgumentException("Current user is not assigned to a gym");
        }

        String email = request.getEmail().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(email);
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPasswordHash(null);
        user.setActive(true);
        user.setEmailVerified(false);
        user.setPlatformRole(null);
        user.setStatus(UserStatus.INVITED);
        user.setGymId(gymId);
        user = userRepository.save(user);

        Gym gym = gymRepository.findById(gymId)
                .orElseThrow(() -> new IllegalArgumentException("Gym not found"));

        GymUser gymUser = new GymUser();
        gymUser.setGym(gym);
        gymUser.setUser(user);
        gymUser.setRole(request.getRole());
        gymUser.setStatus("ACTIVE");
        gymUserRepository.save(gymUser);

        String rawToken = inviteService.createInvite(user, currentUser);
        boolean emailSent = true;
        try {
            emailService.sendUserInvite(
                    user.getEmail(),
                    user.getFirstName(),
                    rawToken,
                    inviteService.getInviteExpiryHours());
        } catch (RuntimeException ex) {
            emailSent = false;
        }

        OnboardUserResponse response = new OnboardUserResponse();
        response.setUserId(user.getUserId());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setRole(request.getRole().name());
        response.setGymId(gymId);
        response.setStatus(user.getStatus().name());
        response.setInviteEmailSent(emailSent);
        return response;
    }

    @Transactional
    public AuthResponse acceptInvite(AcceptInviteRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match");
        }

        Invite invite = inviteService.consumeValidInvite(request.getToken());
        User user = invite.getUser();

        if (user.getStatus() != UserStatus.INVITED) {
            throw new IllegalArgumentException("Invite is no longer valid for this user");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setStatus(UserStatus.ACTIVE);
        user.setEmailVerified(true);
        user.setActive(true);
        userRepository.save(user);

        if (!user.isVendor() && user.getGymId() != null) {
            gymUserRepository
                    .findByGym_GymIdAndUser_UserId(user.getGymId(), user.getUserId())
                    .ifPresent(gu -> {
                        if (gu.getRole() == GymRoles.OWNER) {
                            gymRepository.findById(user.getGymId()).ifPresent(gym -> {
                                if (GymStatus.PENDING_OWNER_ACTIVATION.name().equals(gym.getStatus())) {
                                    gym.setStatus(GymStatus.ACTIVE.name());
                                    gymRepository.save(gym);
                                }
                            });
                        }
                    });
        }

        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        assertCanAuthenticate(user);
        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return buildAuthResponse(user);
    }

    public Map<String, Object> me(User user) {
        String gymRole = resolveGymRole(user);
        return Map.of(
                "userId", user.getUserId(),
                "email", user.getEmail(),
                "firstName", user.getFirstName(),
                "lastName", user.getLastName(),
                "platformRole", user.getPlatformRole() != null ? user.getPlatformRole().name() : "",
                "gymId", user.getGymId() != null ? user.getGymId().toString() : "",
                "gymRole", gymRole != null ? gymRole : "",
                "status", user.getStatus() != null ? user.getStatus().name() : "");
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user.getUserId(), user.getEmail());
        String refreshToken = createRefreshToken(user);
        AuthResponse response = new AuthResponse(
                user.getUserId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                accessToken,
                refreshToken);
        response.setPlatformRole(
                user.getPlatformRole() != null ? user.getPlatformRole().name() : null);
        response.setGymId(user.getGymId());
        response.setGymRole(resolveGymRole(user));
        response.setStatus(user.getStatus() != null ? user.getStatus().name() : null);
        return response;
    }

    private String resolveGymRole(User user) {
        if (user.isVendor() || user.getGymId() == null) {
            return null;
        }
        return gymUserRepository
                .findByGym_GymIdAndUser_UserIdAndStatus(user.getGymId(), user.getUserId(), "ACTIVE")
                .map(gu -> gu.getRole().name())
                .orElse(null);
    }

    private void assertCanAuthenticate(User user) {
        if (!user.isActive() || user.getStatus() == UserStatus.DISABLED) {
            throw new IllegalArgumentException("Account is inactive");
        }
        if (user.getStatus() == UserStatus.INVITED) {
            throw new IllegalArgumentException(
                    "Account is not activated. Please accept your invite and set a password");
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is inactive");
        }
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
        assertCanAuthenticate(user);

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
        if (currentUser.getPasswordHash() == null
                || !passwordEncoder.matches(request.getCurrentPassword(), currentUser.getPasswordHash())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }
        if (passwordEncoder.matches(request.getNewPassword(), currentUser.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from old password");
        }

        currentUser.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(currentUser);
        refreshTokenRepository.revokeAllActiveTokensForUser(currentUser.getUserId());
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail().toLowerCase();
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            return;
        }

        User user = userOpt.get();
        if (!user.isActive() || user.getStatus() != UserStatus.ACTIVE || user.getPasswordHash() == null) {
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
        if (user.getPasswordHash() != null
                && passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from old password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        token.setUsed(true);
        passwordResetTokenRepository.save(token);
        passwordResetTokenRepository.invalidateAllForUser(user.getUserId());

        refreshTokenRepository.revokeAllActiveTokensForUser(user.getUserId());

        return buildAuthResponse(user);
    }
}
