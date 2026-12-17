package com.example.gym_management_system.Vendor.dto;

import com.example.gym_management_system.Common.enums.UserStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateVendorUserStatusRequest {

    @NotNull
    private UserStatus status;
}
