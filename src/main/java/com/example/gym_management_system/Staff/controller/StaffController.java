package com.example.gym_management_system.Staff.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.gym_management_system.Common.enums.StaffOperation;
import com.example.gym_management_system.Common.enums.StaffStatus;
import com.example.gym_management_system.Staff.dto.CreateStaffRequest;
import com.example.gym_management_system.Staff.dto.StaffResponse;
import com.example.gym_management_system.Staff.dto.UpdateStaffRequest;
import com.example.gym_management_system.Staff.dto.UpdateStaffStatusRequest;
import com.example.gym_management_system.Staff.service.StaffService;
import com.example.gym_management_system.User.Entity.User;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @PostMapping
    public ResponseEntity<StaffResponse> create(
            @Valid @RequestBody CreateStaffRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(staffService.create(request, currentUser));
    }

    @GetMapping
    public ResponseEntity<List<StaffResponse>> list(
            @RequestParam UUID gymId,
            @RequestParam(required = false) UUID branchId,
            @RequestParam(required = false) StaffOperation operation,
            @RequestParam(required = false) StaffStatus status,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(
                staffService.list(gymId, branchId, operation, status, currentUser));
    }

    @GetMapping("/{staffId}")
    public ResponseEntity<StaffResponse> get(
            @PathVariable UUID staffId,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(staffService.get(staffId, currentUser));
    }

    @PutMapping("/{staffId}")
    public ResponseEntity<StaffResponse> update(
            @PathVariable UUID staffId,
            @Valid @RequestBody UpdateStaffRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(staffService.update(staffId, request, currentUser));
    }

    @PatchMapping("/{staffId}/status")
    public ResponseEntity<StaffResponse> updateStatus(
            @PathVariable UUID staffId,
            @Valid @RequestBody UpdateStaffStatusRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(staffService.updateStatus(staffId, request, currentUser));
    }
}
