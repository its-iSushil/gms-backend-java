package com.example.gym_management_system.Staff.dto;

import com.example.gym_management_system.Common.enums.StaffStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateStaffStatusRequest {

    @NotNull
    private StaffStatus status;
}
