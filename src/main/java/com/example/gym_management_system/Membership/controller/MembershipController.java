package com.example.gym_management_system.Membership.controller;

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

import com.example.gym_management_system.Common.enums.MembershipStatus;
import com.example.gym_management_system.Membership.dto.CreateMembershipRequest;
import com.example.gym_management_system.Membership.dto.MembershipResponse;
import com.example.gym_management_system.Membership.dto.RenewMembershipRequest;
import com.example.gym_management_system.Membership.dto.UpdateMembershipStatusRequest;
import com.example.gym_management_system.Membership.service.MembershipService;
import com.example.gym_management_system.User.Entity.User;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/memberships")
public class MembershipController {

    private final MembershipService membershipService;

    public MembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @PostMapping
    public ResponseEntity<MembershipResponse> create(
            @Valid @RequestBody CreateMembershipRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(membershipService.create(request, currentUser));
    }

    @PostMapping("/{membershipId}/renew")
    public ResponseEntity<MembershipResponse> renew(
            @PathVariable UUID membershipId,
            @Valid @RequestBody RenewMembershipRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(membershipService.renew(membershipId, request, currentUser));
    }

    @GetMapping
    public ResponseEntity<List<MembershipResponse>> list(
            @RequestParam UUID gymId,
            @RequestParam(required = false) UUID memberId,
            @RequestParam(required = false) MembershipStatus status,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(
                membershipService.list(gymId, memberId, status, currentUser));
    }

    @GetMapping("/{membershipId}")
    public ResponseEntity<MembershipResponse> get(
            @PathVariable UUID membershipId,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(membershipService.get(membershipId, currentUser));
    }

    @PatchMapping("/{membershipId}/status")
    public ResponseEntity<MembershipResponse> updateStatus(
            @PathVariable UUID membershipId,
            @Valid @RequestBody UpdateMembershipStatusRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(
                membershipService.updateStatus(membershipId, request, currentUser));
    }
}
