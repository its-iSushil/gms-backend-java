package com.example.gym_management_system.Gym.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.gym_management_system.Gym.Service.GymService;
import com.example.gym_management_system.Gym.dto.GymResponse;
import com.example.gym_management_system.User.Entity.User;

@RestController
@RequestMapping("/api/v1/gyms")
public class GymController {

    private final GymService gymService;

    public GymController(GymService gymService) {
        this.gymService = gymService;
    }

    @GetMapping("/me")
    public ResponseEntity<List<GymResponse>> getMyGyms(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(gymService.getMyGyms(currentUser));
    }
}
