package com.example.gym_management_system.Staff.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.example.gym_management_system.Common.enums.StaffOperation;
import com.example.gym_management_system.Common.enums.StaffStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StaffResponse {

    private UUID staffId;
    private UUID gymId;
    private UUID branchId;
    private String branchName;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String email;
    private StaffOperation operation;
    private LocalDate joiningDate;
    private StaffStatus status;
    private String notes;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
