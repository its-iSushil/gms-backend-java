package com.example.gym_management_system.Vendor.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.gym_management_system.User.Entity.User;
import com.example.gym_management_system.Vendor.entity.Invite;
import com.example.gym_management_system.Vendor.repository.InviteRepository;

import jakarta.transaction.Transactional;

@Service
public class InviteService {

    private final InviteRepository inviteRepository;
    private final long inviteExpiryHours;

    public InviteService(
            InviteRepository inviteRepository,
            @Value("${app.invite.expiry-hours:72}") long inviteExpiryHours) {
        this.inviteRepository = inviteRepository;
        this.inviteExpiryHours = inviteExpiryHours;
    }

    /**
     * Revokes prior active invites and creates a new one. Returns the raw token (send via email only).
     */
    @Transactional
    public String createInvite(User invitee, User createdBy) {
        inviteRepository.revokeActiveInvitesForUser(invitee.getUserId());

        String rawToken = generateRawToken();
        Invite invite = new Invite();
        invite.setUser(invitee);
        invite.setTokenHash(sha256(rawToken));
        invite.setExpiresAt(OffsetDateTime.now().plusHours(inviteExpiryHours));
        invite.setCreatedBy(createdBy);
        inviteRepository.save(invite);
        return rawToken;
    }

    @Transactional
    public Invite consumeValidInvite(String rawToken) {
        Invite invite = inviteRepository
                .findByTokenHashAndUsedAtIsNullAndRevokedAtIsNull(sha256(rawToken))
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired invite"));

        if (!invite.isUsable()) {
            throw new IllegalArgumentException("Invalid or expired invite");
        }

        invite.setUsedAt(OffsetDateTime.now());
        return inviteRepository.save(invite);
    }

    @Transactional
    public void revokeActiveInvites(User user) {
        inviteRepository.revokeActiveInvitesForUser(user.getUserId());
    }

    public long getInviteExpiryHours() {
        return inviteExpiryHours;
    }

    private String generateRawToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to hash invite token", ex);
        }
    }
}
