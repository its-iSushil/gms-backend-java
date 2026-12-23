package com.example.gym_management_system.Gym.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.example.gym_management_system.Common.enums.GymRoles;
import com.example.gym_management_system.User.Entity.User;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "gym_users")
@Getter
@Setter
public class GymUser {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "gym_user_id", nullable = false, updatable = false)
    private UUID gymUserId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gym_id", nullable = false)
    private Gym gym;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    private GymRoles role;

    @Column(name = "status", nullable = false, length = 30)
    private String status = "ACTIVE";

    @Column(name = "joined_at", nullable = false)
    private OffsetDateTime joinedAt;

    @PrePersist
    void onCreate() {
        joinedAt = OffsetDateTime.now();
    }
}
