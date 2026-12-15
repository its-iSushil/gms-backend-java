package com.example.gym_management_system.Branch.dto;

import java.time.LocalTime;
import java.util.UUID;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateBranchRequest {

    @NotNull
    private UUID gymId;

    @NotBlank
    @Size(max = 150)
    private String branchName;

    @NotBlank
    @Size(max = 50)
    private String branchCode;

    @Email
    @Size(max = 150)
    private String email;

    @Size(max = 20)
    private String phoneNumber;

    private String address;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String state;

    @Size(max = 15)

    private String pincode;
    
    private LocalTime openingTime;

    private LocalTime closingTime;
}
