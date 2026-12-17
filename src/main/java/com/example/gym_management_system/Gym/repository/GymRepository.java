package com.example.gym_management_system.Gym.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gym_management_system.Gym.entity.Gym;

@Repository
public interface GymRepository extends JpaRepository<Gym, UUID> {

    List<Gym> findByOwner_UserId(UUID ownerUserId);

    Optional<Gym> findByGymIdAndOwner_UserId(UUID gymId, UUID ownerUserId);

    long countByStatus(String status);

    List<Gym> findAllByOrderByCreatedAtDesc();

    boolean existsByGymNameIgnoreCaseAndCityIgnoreCase(String gymName, String city);
}
