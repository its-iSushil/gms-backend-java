package com.example.gym_management_system.MembershipPlan.controller;

import com.example.gym_management_system.MembershipPlan.dto.*;
import com.example.gym_management_system.MembershipPlan.service.MembershipPlanService;
import com.example.gym_management_system.User.Entity.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1/membership-plans")
public class MembershipPlanController {

    private final MembershipPlanService membershipPlanService;
    public MembershipPlanController(MembershipPlanService membershipPlanService) {
        this.membershipPlanService = membershipPlanService;
    }

    @PostMapping
    public ResponseEntity<MembershipPlanResponse> create(
            @Valid @RequestBody CreateMembershipPlanRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(membershipPlanService.create(request, currentUser));
    }

    @GetMapping
    public ResponseEntity<List<MembershipPlanResponse>> list(
            @RequestParam UUID gymId,
            @RequestParam(required = false) UUID branchId,
            @RequestParam(required = false) Boolean activeOnly,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(
                membershipPlanService.list(gymId, branchId, activeOnly, currentUser));
    }

    @GetMapping("/{planId}")
    public ResponseEntity<MembershipPlanResponse> get(
            @PathVariable UUID planId,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(membershipPlanService.get(planId, currentUser));
    }

    @PutMapping("/{planId}")
    public ResponseEntity<MembershipPlanResponse> update(
            @PathVariable UUID planId,
            @Valid @RequestBody UpdateMembershipPlanRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(
                membershipPlanService.update(planId, request, currentUser));
    }
    
    @PatchMapping("/{planId}/status")
    public ResponseEntity<MembershipPlanResponse> updateStatus(
            @PathVariable UUID planId,
            @Valid @RequestBody UpdateMembershipPlanStatusRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(
                membershipPlanService.updateStatus(planId, request, currentUser));
    }
}