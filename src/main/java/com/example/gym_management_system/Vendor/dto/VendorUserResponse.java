package com.example.gym_management_system.Vendor.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VendorUserResponse {
    private UUID userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String platformRole;
    private String status;
    private boolean active;
    private boolean inviteEmailSent;
    private OffsetDateTime createdAt;
}
