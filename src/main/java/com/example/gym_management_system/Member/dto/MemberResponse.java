package com.example.gym_management_system.Member.dto;

import java.time.LocalDate;
import java.util.UUID;

import com.example.gym_management_system.Common.enums.Gender;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberResponse {

    private UUID memberId;
    private UUID gymId;
    private UUID branchId;
    private String branchName;

    private UUID userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;

    private Gender gender;
    private LocalDate dateOfBirth;
    private String city;
    private String address;
    private String emergencyContactName;
    private String emergencyContactNumber;

    private UUID assignedTrainerId;
    private String assignedTrainerName;

    private LocalDate joiningDate;
    private String status;
}
