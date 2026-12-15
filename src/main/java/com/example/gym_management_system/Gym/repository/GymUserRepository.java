package com.example.gym_management_system.Gym.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gym_management_system.Gym.entity.GymUser;

public interface GymUserRepository extends JpaRepository<GymUser, UUID> {
    
    boolean existsByGym_GymIdAndUser_UserId(UUID gymId, UUID userId);

    Optional<GymUser> findByGym_GymIdAndUser_UserId(UUID gymId, UUID userId);

    List<GymUser> findByUser_UserIdAndStatus(UUID userId, String status);

    Optional<GymUser> findByGym_GymIdAndUser_UserIdAndStatus(UUID gymId, UUID userId, String status);
}
