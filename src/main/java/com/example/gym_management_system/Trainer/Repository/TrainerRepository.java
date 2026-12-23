package com.example.gym_management_system.Trainer.Repository;


import com.example.gym_management_system.Trainer.entity.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrainerRepository extends JpaRepository<Trainer, UUID> {

    boolean existsByGym_GymIdAndUser_UserId(UUID gymId, UUID userId);

    List<Trainer> findByGym_GymIdOrderByCreatedAtDesc(UUID gymId);

    List<Trainer> findByGym_GymIdAndBranch_BranchIdOrderByCreatedAtDesc(UUID gymId, UUID branchId);
    
    Optional<Trainer> findByTrainerIdAndGym_GymId(UUID trainerId, UUID gymId);
}