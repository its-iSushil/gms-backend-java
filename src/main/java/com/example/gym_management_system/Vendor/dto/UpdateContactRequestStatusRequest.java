package com.example.gym_management_system.Vendor.dto;

import com.example.gym_management_system.Common.enums.ContactRequestStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateContactRequestStatusRequest {

    @NotNull
    private ContactRequestStatus status;

    @Size(max = 2000)
    private String notes;

    @Size(max = 2000)
    private String rejectionReason;
}
