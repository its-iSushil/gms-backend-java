package com.example.gym_management_system.Vendor.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VendorGymResponse {
    private UUID gymId;
    private String gymName;
    private String status;
    private String email;
    private String phoneNumber;
    private String address;
    private String city;
    private String state;
    private String country;
    private String pincode;
    private UUID ownerUserId;
    private String ownerEmail;
    private String ownerFirstName;
    private String ownerLastName;
    private String ownerStatus;
    private boolean inviteEmailSent;
    private OffsetDateTime createdAt;
}
