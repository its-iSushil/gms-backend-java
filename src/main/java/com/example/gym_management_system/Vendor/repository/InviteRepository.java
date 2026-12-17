package com.example.gym_management_system.Vendor.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.gym_management_system.Vendor.entity.Invite;

public interface InviteRepository extends JpaRepository<Invite, UUID> {

    Optional<Invite> findByTokenHashAndUsedAtIsNullAndRevokedAtIsNull(String tokenHash);

    List<Invite> findTop10ByUsedAtIsNullAndRevokedAtIsNullOrderByCreatedAtDesc();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Invite i
            SET i.revokedAt = CURRENT_TIMESTAMP
            WHERE i.user.userId = :userId
              AND i.usedAt IS NULL
              AND i.revokedAt IS NULL
            """)
    int revokeActiveInvitesForUser(@Param("userId") UUID userId);
}
