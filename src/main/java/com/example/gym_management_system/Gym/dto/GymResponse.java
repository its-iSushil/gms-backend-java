package com.example.gym_management_system.Gym.dto;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GymResponse {
    private UUID gymId;
    private String gymName;
    private UUID ownerUserId;
    private String email;
    private String phoneNumber;
    private String address;
    private String city;
    private String state;
    private String country;
    private String pincode;
    private String status;
    private String role;
}
