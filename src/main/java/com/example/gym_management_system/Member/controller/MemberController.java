package com.example.gym_management_system.Member.controller;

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

import com.example.gym_management_system.Member.dto.CreateMemberRequest;
import com.example.gym_management_system.Member.dto.MemberResponse;
import com.example.gym_management_system.Member.dto.UpdateMemberRequest;
import com.example.gym_management_system.Member.dto.UpdateMemberStatusRequest;
import com.example.gym_management_system.Member.service.MemberService;
import com.example.gym_management_system.User.Entity.User;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity<MemberResponse> create(
            @Valid @RequestBody CreateMemberRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(memberService.createMember(request, currentUser));
    }

    @GetMapping
    public ResponseEntity<List<MemberResponse>> list(
            @RequestParam UUID gymId,
            @RequestParam(required = false) UUID branchId,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(memberService.listMembers(gymId, branchId, currentUser));
    }

    @GetMapping("/{memberId}")
    public ResponseEntity<MemberResponse> get(
            @PathVariable UUID memberId,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(memberService.getMember(memberId, currentUser));
    }

    @PutMapping("/{memberId}")
    public ResponseEntity<MemberResponse> update(
            @PathVariable UUID memberId,
            @Valid @RequestBody UpdateMemberRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(memberService.updateMember(memberId, request, currentUser));
    }

    @PatchMapping("/{memberId}/status")
    public ResponseEntity<MemberResponse> updateStatus(
            @PathVariable UUID memberId,
            @Valid @RequestBody UpdateMemberStatusRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(memberService.updateStatus(memberId, request, currentUser));
    }
}
