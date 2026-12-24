package com.example.gym_management_system.Member.dto;

import java.time.LocalDate;
import java.util.UUID;

import com.example.gym_management_system.Common.enums.Gender;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateMemberRequest {

    private UUID branchId;

    private UUID assignedTrainerId;

    /** When true, clears assigned trainer. */
    private Boolean clearAssignedTrainer;

    private Gender gender;

    private LocalDate dateOfBirth;

    @Size(max = 100)
    private String city;

    private String address;

    @Size(max = 150)
    private String emergencyContactName;

    @Size(max = 20)
    private String emergencyContactNumber;

    private LocalDate joiningDate;
}
