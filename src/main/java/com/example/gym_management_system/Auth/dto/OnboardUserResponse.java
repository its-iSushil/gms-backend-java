package com.example.gym_management_system.Auth.dto;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OnboardUserResponse {
    private UUID userId;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private UUID gymId;
    private String status;
    private boolean inviteEmailSent;
}
