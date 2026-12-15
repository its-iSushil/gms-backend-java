package com.example.gym_management_system.Branch.dto;

import java.time.LocalTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BranchResponse {
    
    private UUID branchId;
    private UUID gymId;
    private String branchName;
    private String branchCode;
    private String email;
    private String phoneNumber;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private UUID managerUserId;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private String status;
}
