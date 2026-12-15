package com.example.gym_management_system.Branch.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.gym_management_system.Branch.dto.AssignManagerRequest;
import com.example.gym_management_system.Branch.dto.BranchResponse;
import com.example.gym_management_system.Branch.dto.CreateBranchRequest;
import com.example.gym_management_system.Branch.service.BranchService;
import com.example.gym_management_system.User.Entity.User;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/branches")
public class BranchController {
    
    private final BranchService branchService;
    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }
    
    @PostMapping
    public ResponseEntity<BranchResponse> createBranch(
            @Valid @RequestBody CreateBranchRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(branchService.createBranch(request, currentUser));
    }
    
    @GetMapping("/list")
    public ResponseEntity<List<BranchResponse>> listBranches(
            @RequestParam UUID gymId,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(branchService.listBranches(gymId, currentUser));
    }

    @GetMapping("/{branchId}")
    public ResponseEntity<BranchResponse> getBranch(
            @PathVariable UUID branchId,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(branchService.getBranch(branchId, currentUser));
    }
    
    @PostMapping("/{branchId}/manager")
    public ResponseEntity<BranchResponse> assignManager(
            @PathVariable UUID branchId,
            @Valid @RequestBody AssignManagerRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(
                branchService.assignManager(branchId, request, currentUser));
    }
}
