package com.example.gym_management_system.Vendor.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.gym_management_system.Common.enums.ContactRequestStatus;
import com.example.gym_management_system.Common.enums.PlatformRole;
import com.example.gym_management_system.User.Entity.User;
import com.example.gym_management_system.Vendor.dto.ContactRequestResponse;
import com.example.gym_management_system.Vendor.dto.CreateVendorGymRequest;
import com.example.gym_management_system.Vendor.dto.CreateVendorUserRequest;
import com.example.gym_management_system.Vendor.dto.UpdateContactRequestStatusRequest;
import com.example.gym_management_system.Vendor.dto.UpdateVendorUserStatusRequest;
import com.example.gym_management_system.Vendor.dto.VendorDashboardResponse;
import com.example.gym_management_system.Vendor.dto.VendorGymResponse;
import com.example.gym_management_system.Vendor.dto.VendorUserResponse;
import com.example.gym_management_system.Vendor.service.ContactRequestService;
import com.example.gym_management_system.Vendor.service.VendorDashboardService;
import com.example.gym_management_system.Vendor.service.VendorGymService;
import com.example.gym_management_system.Vendor.service.VendorUserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/vendor")
public class VendorController {

    private final VendorDashboardService vendorDashboardService;
    private final ContactRequestService contactRequestService;
    private final VendorGymService vendorGymService;
    private final VendorUserService vendorUserService;

    public VendorController(
            VendorDashboardService vendorDashboardService,
            ContactRequestService contactRequestService,
            VendorGymService vendorGymService,
            VendorUserService vendorUserService) {
        this.vendorDashboardService = vendorDashboardService;
        this.contactRequestService = contactRequestService;
        this.vendorGymService = vendorGymService;
        this.vendorUserService = vendorUserService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<VendorDashboardResponse> dashboard(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(vendorDashboardService.getDashboard(currentUser));
    }

    @GetMapping("/contact-requests")
    public ResponseEntity<List<ContactRequestResponse>> listContactRequests(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) ContactRequestStatus status,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(contactRequestService.list(currentUser, status, search));
    }

    @GetMapping("/contact-requests/{requestId}")
    public ResponseEntity<ContactRequestResponse> getContactRequest(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID requestId) {
        return ResponseEntity.ok(contactRequestService.getById(currentUser, requestId));
    }

    @PatchMapping("/contact-requests/{requestId}/status")
    public ResponseEntity<ContactRequestResponse> updateContactRequestStatus(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID requestId,
            @Valid @RequestBody UpdateContactRequestStatusRequest request) {
        return ResponseEntity.ok(
                contactRequestService.updateStatus(currentUser, requestId, request));
    }

    @PostMapping("/gyms")
    public ResponseEntity<VendorGymResponse> createGym(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody CreateVendorGymRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vendorGymService.createGymAndOwner(currentUser, request));
    }

    @GetMapping("/gyms")
    public ResponseEntity<List<VendorGymResponse>> listGyms(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(vendorGymService.listGyms(currentUser));
    }

    @GetMapping("/gyms/{gymId}")
    public ResponseEntity<VendorGymResponse> getGym(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID gymId) {
        return ResponseEntity.ok(vendorGymService.getGym(currentUser, gymId));
    }

    @PostMapping("/gyms/{gymId}/owner/resend-invite")
    public ResponseEntity<VendorGymResponse> resendOwnerInvite(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID gymId) {
        return ResponseEntity.ok(vendorGymService.resendOwnerInvite(currentUser, gymId));
    }

    @GetMapping("/users")
    public ResponseEntity<List<VendorUserResponse>> listUsers(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) PlatformRole role) {
        return ResponseEntity.ok(vendorUserService.list(currentUser, role));
    }

    @PostMapping("/users")
    public ResponseEntity<VendorUserResponse> createUser(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody CreateVendorUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vendorUserService.create(currentUser, request));
    }

    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<VendorUserResponse> updateUserStatus(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateVendorUserStatusRequest request) {
        return ResponseEntity.ok(vendorUserService.updateStatus(currentUser, userId, request));
    }

    @PostMapping("/users/{userId}/resend-invite")
    public ResponseEntity<VendorUserResponse> resendUserInvite(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID userId) {
        return ResponseEntity.ok(vendorUserService.resendInvite(currentUser, userId));
    }

    @PostMapping("/users/{userId}/force-password-reset")
    public ResponseEntity<VendorUserResponse> forcePasswordReset(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID userId) {
        return ResponseEntity.ok(vendorUserService.forcePasswordReset(currentUser, userId));
    }
}
