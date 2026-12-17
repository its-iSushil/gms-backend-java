package com.example.gym_management_system.Vendor.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.gym_management_system.Auth.repository.RefreshTokenRepository;
import com.example.gym_management_system.Auth.service.EmailService;
import com.example.gym_management_system.Common.enums.PlatformRole;
import com.example.gym_management_system.Common.enums.UserStatus;
import com.example.gym_management_system.Common.service.AuthorizationService;
import com.example.gym_management_system.User.Entity.User;
import com.example.gym_management_system.User.Repository.UserRepository;
import com.example.gym_management_system.Vendor.dto.CreateVendorUserRequest;
import com.example.gym_management_system.Vendor.dto.UpdateVendorUserStatusRequest;
import com.example.gym_management_system.Vendor.dto.VendorUserResponse;

import jakarta.transaction.Transactional;

@Service
public class VendorUserService {

    private final UserRepository userRepository;
    private final InviteService inviteService;
    private final EmailService emailService;
    private final AuthorizationService authorizationService;
    private final RefreshTokenRepository refreshTokenRepository;

    public VendorUserService(
            UserRepository userRepository,
            InviteService inviteService,
            EmailService emailService,
            AuthorizationService authorizationService,
            RefreshTokenRepository refreshTokenRepository) {
        this.userRepository = userRepository;
        this.inviteService = inviteService;
        this.emailService = emailService;
        this.authorizationService = authorizationService;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public List<VendorUserResponse> list(User vendor, PlatformRole roleFilter) {
        authorizationService.requireVendor(vendor);
        List<User> users = roleFilter == null
                ? userRepository.findByPlatformRoleIsNotNull()
                : userRepository.findByPlatformRole(roleFilter);
        return users.stream().map(u -> toResponse(u, false)).toList();
    }

    @Transactional
    public VendorUserResponse create(User vendor, CreateVendorUserRequest request) {
        authorizationService.requireVendor(vendor);

        PlatformRole role = request.getPlatformRole();
        if (role != PlatformRole.VENDOR && role != PlatformRole.VENDOR_ADMIN) {
            throw new IllegalArgumentException("Vendor can only create VENDOR or VENDOR_ADMIN users");
        }
        if (role == PlatformRole.VENDOR_ADMIN
                && vendor.getPlatformRole() != PlatformRole.VENDOR_ADMIN) {
            throw new IllegalArgumentException("Only VENDOR_ADMIN can create another VENDOR_ADMIN");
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
        user.setPlatformRole(role);
        user.setStatus(UserStatus.INVITED);
        user.setGymId(null);
        user = userRepository.save(user);

        String rawToken = inviteService.createInvite(user, vendor);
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
        return toResponse(user, emailSent);
    }

    @Transactional
    public VendorUserResponse updateStatus(
            User vendor, UUID userId, UpdateVendorUserStatusRequest request) {
        authorizationService.requireVendor(vendor);
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!target.isVendor()) {
            throw new IllegalArgumentException("Only vendor platform users can be updated here");
        }
        if (target.getUserId().equals(vendor.getUserId())) {
            throw new IllegalArgumentException("Cannot change your own status");
        }
        if (request.getStatus() != UserStatus.ACTIVE && request.getStatus() != UserStatus.DISABLED) {
            throw new IllegalArgumentException("Status must be ACTIVE or DISABLED");
        }
        if (request.getStatus() == UserStatus.ACTIVE && target.getPasswordHash() == null) {
            throw new IllegalArgumentException("Invited users must accept invite before becoming ACTIVE");
        }

        target.setStatus(request.getStatus());
        target.setActive(request.getStatus() == UserStatus.ACTIVE);
        if (request.getStatus() == UserStatus.DISABLED) {
            refreshTokenRepository.revokeAllActiveTokensForUser(target.getUserId());
            inviteService.revokeActiveInvites(target);
        }
        return toResponse(userRepository.save(target), false);
    }

    @Transactional
    public VendorUserResponse resendInvite(User vendor, UUID userId) {
        authorizationService.requireVendor(vendor);
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!target.isVendor()) {
            throw new IllegalArgumentException("Only vendor platform users can be updated here");
        }
        if (target.getStatus() != UserStatus.INVITED) {
            throw new IllegalArgumentException("User has already activated their account");
        }

        String rawToken = inviteService.createInvite(target, vendor);
        boolean emailSent = true;
        try {
            emailService.sendUserInvite(
                    target.getEmail(),
                    target.getFirstName(),
                    rawToken,
                    inviteService.getInviteExpiryHours());
        } catch (RuntimeException ex) {
            emailSent = false;
        }
        return toResponse(target, emailSent);
    }

    @Transactional
    public VendorUserResponse forcePasswordReset(User vendor, UUID userId) {
        authorizationService.requireVendor(vendor);
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!target.isVendor()) {
            throw new IllegalArgumentException("Only vendor platform users can be updated here");
        }

        refreshTokenRepository.revokeAllActiveTokensForUser(target.getUserId());
        target.setStatus(UserStatus.INVITED);
        target.setPasswordHash(null);
        target.setActive(true);
        userRepository.save(target);

        String rawToken = inviteService.createInvite(target, vendor);
        boolean emailSent = true;
        try {
            emailService.sendUserInvite(
                    target.getEmail(),
                    target.getFirstName(),
                    rawToken,
                    inviteService.getInviteExpiryHours());
        } catch (RuntimeException ex) {
            emailSent = false;
        }
        return toResponse(target, emailSent);
    }

    private VendorUserResponse toResponse(User user, boolean inviteEmailSent) {
        VendorUserResponse response = new VendorUserResponse();
        response.setUserId(user.getUserId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setPlatformRole(
                user.getPlatformRole() != null ? user.getPlatformRole().name() : null);
        response.setStatus(user.getStatus() != null ? user.getStatus().name() : null);
        response.setActive(user.isActive());
        response.setInviteEmailSent(inviteEmailSent);
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }
}
