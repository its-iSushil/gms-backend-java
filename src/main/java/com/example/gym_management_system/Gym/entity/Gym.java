package com.example.gym_management_system.Gym.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.example.gym_management_system.User.Entity.User;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "gyms")
@Getter
@Setter
public class Gym {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "gym_id", nullable = false, updatable = false)
    private UUID gymId;

    @Column(name = "gym_name", nullable = false, length = 200)
    private String gymName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false)
    private User owner;

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "address")
    private String address;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "pincode", length = 15)
    private String pincode;

    @Column(name = "logo_url")
    private String logoUrl;

    /** PENDING_OWNER_ACTIVATION | ACTIVE | SUSPENDED — see GymStatus */
    @Column(name = "status", nullable = false, length = 30)
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
    }
    
    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
