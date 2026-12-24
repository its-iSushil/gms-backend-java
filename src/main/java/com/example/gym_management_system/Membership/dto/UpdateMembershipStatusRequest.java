package com.example.gym_management_system.Membership.dto;

import com.example.gym_management_system.Common.enums.MembershipStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateMembershipStatusRequest {

    @NotNull
    private MembershipStatus status;
}
