package com.example.gym_management_system.Auth.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import com.example.gym_management_system.Auth.entity.PasswordResetToken;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {
    
    @Modifying
    @Query("""
            update PasswordResetToken t
            set t.used = true
            where t.user.userId = :userId and t.used = false
            """)
    void invalidateAllForUser(@Param("userId") UUID userId);
    Optional<PasswordResetToken> findFirstByUser_UserIdAndUsedFalseOrderByCreatedAtDesc(UUID userId);
    Optional<PasswordResetToken> findByResetTokenHashAndUsedFalse(String resetTokenHash);

}
