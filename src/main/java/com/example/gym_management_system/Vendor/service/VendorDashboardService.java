package com.example.gym_management_system.Vendor.service;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.example.gym_management_system.Common.enums.ContactRequestStatus;
import com.example.gym_management_system.Common.enums.GymStatus;
import com.example.gym_management_system.Common.service.AuthorizationService;
import com.example.gym_management_system.Gym.repository.GymRepository;
import com.example.gym_management_system.User.Entity.User;
import com.example.gym_management_system.Vendor.dto.VendorDashboardResponse;
import com.example.gym_management_system.Vendor.repository.ContactRequestRepository;
import com.example.gym_management_system.Vendor.repository.InviteRepository;

import jakarta.transaction.Transactional;

@Service
public class VendorDashboardService {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    private final AuthorizationService authorizationService;
    private final ContactRequestRepository contactRequestRepository;
    private final GymRepository gymRepository;
    private final InviteRepository inviteRepository;
    private final ContactRequestService contactRequestService;

    public VendorDashboardService(
            AuthorizationService authorizationService,
            ContactRequestRepository contactRequestRepository,
            GymRepository gymRepository,
            InviteRepository inviteRepository,
            ContactRequestService contactRequestService) {
        this.authorizationService = authorizationService;
        this.contactRequestRepository = contactRequestRepository;
        this.gymRepository = gymRepository;
        this.inviteRepository = inviteRepository;
        this.contactRequestService = contactRequestService;
    }

    @Transactional
    public VendorDashboardResponse getDashboard(User vendor) {
        authorizationService.requireVendor(vendor);

        VendorDashboardResponse response = new VendorDashboardResponse();
        response.setNewRequests(contactRequestRepository.countByStatus(ContactRequestStatus.NEW));
        response.setTotalGyms(gymRepository.count());
        response.setActiveGyms(gymRepository.countByStatus(GymStatus.ACTIVE.name()));
        response.setPendingActivationGyms(
                gymRepository.countByStatus(GymStatus.PENDING_OWNER_ACTIVATION.name()));
        response.setSuspendedGyms(gymRepository.countByStatus(GymStatus.SUSPENDED.name()));
        response.setLatestRequests(
                contactRequestRepository.findTop10ByOrderByCreatedAtDesc().stream()
                        .map(contactRequestService::toResponse)
                        .toList());
        response.setPendingInvites(
                inviteRepository.findTop10ByUsedAtIsNullAndRevokedAtIsNullOrderByCreatedAtDesc()
                        .stream()
                        .map(invite -> {
                            VendorDashboardResponse.PendingInviteSummary summary =
                                    new VendorDashboardResponse.PendingInviteSummary();
                            User user = invite.getUser();
                            summary.setEmail(user.getEmail());
                            summary.setFirstName(user.getFirstName());
                            summary.setLastName(user.getLastName());
                            summary.setExpiresAt(invite.getExpiresAt().format(ISO));
                            summary.setCreatedAt(invite.getCreatedAt().format(ISO));
                            return summary;
                        })
                        .toList());
        return response;
    }
}
