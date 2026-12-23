package com.example.gym_management_system.MembershipPlan.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateMembershipPlanStatusRequest {

    @NotNull
    private Boolean active;
}
