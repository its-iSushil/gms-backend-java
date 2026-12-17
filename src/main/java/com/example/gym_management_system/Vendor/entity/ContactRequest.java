package com.example.gym_management_system.Vendor.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.example.gym_management_system.Common.enums.ContactRequestStatus;
import com.example.gym_management_system.Gym.entity.Gym;
import com.example.gym_management_system.User.Entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "contact_requests")
@Getter
@Setter
public class ContactRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "request_id", nullable = false, updatable = false)
    private UUID requestId;

    @Column(name = "owner_first_name", nullable = false, length = 100)
    private String ownerFirstName;

    @Column(name = "owner_last_name", nullable = false, length = 100)
    private String ownerLastName;

    @Column(name = "owner_email", nullable = false, length = 150)
    private String ownerEmail;

    @Column(name = "owner_phone", length = 20)
    private String ownerPhone;

    @Column(name = "owner_city", length = 100)
    private String ownerCity;

    @Column(name = "owner_state", length = 100)
    private String ownerState;

    @Column(name = "owner_country", length = 100)
    private String ownerCountry;

    @Column(name = "gym_name", nullable = false, length = 200)
    private String gymName;

    @Column(name = "gym_address")
    private String gymAddress;

    @Column(name = "gym_city", length = 100)
    private String gymCity;

    @Column(name = "gym_state", length = 100)
    private String gymState;

    @Column(name = "gym_phone", length = 20)
    private String gymPhone;

    @Column(name = "gym_email", length = 150)
    private String gymEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ContactRequestStatus status = ContactRequestStatus.NEW;

    @Column(name = "notes")
    private String notes;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handled_by")
    private User handledBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "converted_gym_id")
    private Gym convertedGym;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (status == null) {
            status = ContactRequestStatus.NEW;
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
