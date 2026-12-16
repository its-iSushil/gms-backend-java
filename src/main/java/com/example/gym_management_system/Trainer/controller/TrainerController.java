package com.example.gym_management_system.Trainer.controller;

import com.example.gym_management_system.Trainer.dto.CreateTrainerRequest;
import com.example.gym_management_system.Trainer.dto.TrainerResponse;
import com.example.gym_management_system.Trainer.dto.UpdateTrainerRequest;
import com.example.gym_management_system.Trainer.dto.UpdateTrainerStatusRequest;
import com.example.gym_management_system.Trainer.service.TrainerService;
import com.example.gym_management_system.User.Entity.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/trainers")
public class TrainerController {

    private final TrainerService trainerService;

    public TrainerController(TrainerService trainerService) {
        this.trainerService = trainerService;
    }

    @PostMapping
    public ResponseEntity<TrainerResponse> create(
            @Valid @RequestBody CreateTrainerRequest request,
            @AuthenticationPrincipal User currentUser) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(trainerService.createTrainer(request, currentUser));
    }

    @GetMapping
    public ResponseEntity<List<TrainerResponse>> list(
            @RequestParam UUID gymId,
            @RequestParam(required = false) UUID branchId,
            @AuthenticationPrincipal User currentUser) {

        return ResponseEntity.ok(
                trainerService.listTrainers(gymId, branchId, currentUser));
    }

    @GetMapping("/{trainerId}")
    public ResponseEntity<TrainerResponse> get(
            @PathVariable UUID trainerId,
            @AuthenticationPrincipal User currentUser) {

        return ResponseEntity.ok(trainerService.getTrainer(trainerId, currentUser));
    }

    @PutMapping("/{trainerId}")
    public ResponseEntity<TrainerResponse> update(
            @PathVariable UUID trainerId,
            @Valid @RequestBody UpdateTrainerRequest request,
            @AuthenticationPrincipal User currentUser) {

        return ResponseEntity.ok(
                trainerService.updateTrainer(trainerId, request, currentUser));
    }

    @PatchMapping("/{trainerId}/status")
    public ResponseEntity<TrainerResponse> updateStatus(
            @PathVariable UUID trainerId,
            @Valid @RequestBody UpdateTrainerStatusRequest request,
            @AuthenticationPrincipal User currentUser) {
                
        return ResponseEntity.ok(
                trainerService.updateStatus(trainerId, request, currentUser));
    }
}
