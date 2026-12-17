package com.example.gym_management_system.Vendor.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VendorDashboardResponse {
    private long newRequests;
    private long totalGyms;
    private long activeGyms;
    private long pendingActivationGyms;
    private long suspendedGyms;
    private List<ContactRequestResponse> latestRequests;
    private List<PendingInviteSummary> pendingInvites;

    @Getter
    @Setter
    public static class PendingInviteSummary {
        private String email;
        private String firstName;
        private String lastName;
        private String expiresAt;
        private String createdAt;
    }
}
