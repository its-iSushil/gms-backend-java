package com.example.gym_management_system.Vendor.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactRequestResponse {
    private UUID requestId;
    private String ownerFirstName;
    private String ownerLastName;
    private String ownerEmail;
    private String ownerPhone;
    private String ownerCity;
    private String ownerState;
    private String ownerCountry;
    private String gymName;
    private String gymAddress;
    private String gymCity;
    private String gymState;
    private String gymPhone;
    private String gymEmail;
    private String status;
    private String notes;
    private String rejectionReason;
    private UUID handledByUserId;
    private UUID convertedGymId;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
