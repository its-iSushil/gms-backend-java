package com.example.gym_management_system.Branch.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GenerationType;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.example.gym_management_system.Common.enums.GymRoles;
import com.example.gym_management_system.Gym.entity.Gym;
import com.example.gym_management_system.User.Entity.User;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "branch_users")
@Getter
@Setter
public class BranchUser {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "branch_user_id", nullable = false, updatable = false)
    private UUID branchUserId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gym_id", nullable = false)
    private Gym gym;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    private GymRoles role;

    @Column(name = "assigned_at", nullable = false)
    private OffsetDateTime assignedAt;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "effective_from")
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;
    
    @PrePersist
    void onCreate() {
        assignedAt = OffsetDateTime.now();
    }
}
