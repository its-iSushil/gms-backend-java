package com.example.gym_management_system.Trainer.service;


import com.example.gym_management_system.Branch.entity.Branch;
import com.example.gym_management_system.Branch.entity.BranchUser;
import com.example.gym_management_system.Branch.repository.BranchRepository;
import com.example.gym_management_system.Branch.repository.BranchUserRepository;
import com.example.gym_management_system.Common.enums.GymRoles;
import com.example.gym_management_system.Gym.entity.Gym;
import com.example.gym_management_system.Gym.entity.GymUser;
import com.example.gym_management_system.Gym.repository.GymRepository;
import com.example.gym_management_system.Gym.repository.GymUserRepository;
import com.example.gym_management_system.Trainer.Repository.TrainerRepository;
import com.example.gym_management_system.Trainer.dto.CreateTrainerRequest;
import com.example.gym_management_system.Trainer.dto.TrainerResponse;
import com.example.gym_management_system.Trainer.dto.UpdateTrainerRequest;
import com.example.gym_management_system.Trainer.dto.UpdateTrainerStatusRequest;
import com.example.gym_management_system.Trainer.entity.Trainer;
import com.example.gym_management_system.User.Entity.User;
import com.example.gym_management_system.User.Repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final GymRepository gymRepository;
    private final GymUserRepository gymUserRepository;
    private final BranchRepository branchRepository;
    private final BranchUserRepository branchUserRepository;
    private final UserRepository userRepository;

    public TrainerService(
            TrainerRepository trainerRepository,
            GymRepository gymRepository,
            GymUserRepository gymUserRepository,
            BranchRepository branchRepository,
            BranchUserRepository branchUserRepository,
            UserRepository userRepository) {
        this.trainerRepository = trainerRepository;
        this.gymRepository = gymRepository;
        this.gymUserRepository = gymUserRepository;
        this.branchRepository = branchRepository;
        this.branchUserRepository = branchUserRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TrainerResponse createTrainer(CreateTrainerRequest request, User currentUser) {
        GymUser actor = requireOwnerOrManager(request.getGymId(), currentUser);
        Gym gym = gymRepository.findById(request.getGymId())
                .orElseThrow(() -> new IllegalArgumentException("Gym not found"));
        Branch branch = branchRepository
                .findByBranchIdAndGym_GymId(request.getBranchId(), request.getGymId())
                .orElseThrow(() -> new IllegalArgumentException("Branch not found in this gym"));
        User trainerAccount = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!trainerAccount.isActive()) {
            throw new IllegalArgumentException("User account is inactive");
        }
        if (trainerRepository.existsByGym_GymIdAndUser_UserId(
                gym.getGymId(), trainerAccount.getUserId())) {
            throw new IllegalArgumentException("User is already a trainer in this gym");
        }
        // Link role at gym level (do not create login here)
        GymUser existingGymUser = gymUserRepository
                .findByGym_GymIdAndUser_UserId(gym.getGymId(), trainerAccount.getUserId())
                .orElse(null);
        if (existingGymUser == null) {
            GymUser gymUser = new GymUser();
            gymUser.setGym(gym);
            gymUser.setUser(trainerAccount);
            gymUser.setRole(GymRoles.TRAINER);
            gymUser.setStatus("ACTIVE");
            gymUserRepository.save(gymUser);
        } else if (existingGymUser.getRole() == GymRoles.OWNER) {
            throw new IllegalArgumentException("Owner cannot be onboarded as trainer");
        } else if (existingGymUser.getRole() != GymRoles.TRAINER) {
            throw new IllegalArgumentException(
                    "User already has role " + existingGymUser.getRole() + " in this gym");
        }
        // Link role at branch level
        boolean alreadyOnBranch = branchUserRepository
                .existsByBranch_BranchIdAndUser_UserIdAndRoleAndActiveTrue(
                        branch.getBranchId(), trainerAccount.getUserId(), GymRoles.TRAINER);
        if (!alreadyOnBranch) {
            BranchUser branchUser = new BranchUser();
            branchUser.setGym(gym);
            branchUser.setBranch(branch);
            branchUser.setUser(trainerAccount);
            branchUser.setRole(GymRoles.TRAINER);
            branchUser.setActive(true);
            branchUserRepository.save(branchUser);
        }
        Trainer trainer = new Trainer();
        trainer.setGym(gym);
        trainer.setBranch(branch);
        trainer.setUser(trainerAccount);
        trainer.setSpecialization(request.getSpecialization());
        trainer.setExperienceYears(request.getExperienceYears());
        trainer.setCertification(request.getCertification());
        trainer.setJoiningDate(request.getJoiningDate());
        trainer.setSalary(request.getSalary());
        trainer.setEmploymentStatus("ACTIVE");
        return toResponse(trainerRepository.save(trainer), actor.getRole());
    }

    @Transactional(readOnly = true)
    public List<TrainerResponse> listTrainers(UUID gymId, UUID branchId, User currentUser) {
        GymUser actor = requireOwnerOrManager(gymId, currentUser);
        List<Trainer> trainers = (branchId == null)
                ? trainerRepository.findByGym_GymIdOrderByCreatedAtDesc(gymId)
                : trainerRepository.findByGym_GymIdAndBranch_BranchIdOrderByCreatedAtDesc(
                        gymId, branchId);
        return trainers.stream()
                .map(t -> toResponse(t, actor.getRole()))
                .toList();
    }

    @Transactional(readOnly = true)
    public TrainerResponse getTrainer(UUID trainerId, User currentUser) {
        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found"));
        GymUser actor = requireOwnerOrManager(trainer.getGym().getGymId(), currentUser);
        return toResponse(trainer, actor.getRole());
    }

    @Transactional
    public TrainerResponse updateTrainer(
            UUID trainerId, UpdateTrainerRequest request, User currentUser) {
        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found"));
        GymUser actor = requireOwnerOrManager(trainer.getGym().getGymId(), currentUser);
        if (request.getBranchId() != null
                && !request.getBranchId().equals(trainer.getBranch().getBranchId())) {
            Branch branch = branchRepository
                    .findByBranchIdAndGym_GymId(
                            request.getBranchId(), trainer.getGym().getGymId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Branch not found in this gym"));
            trainer.setBranch(branch);
        }
        if (request.getSpecialization() != null) {
            trainer.setSpecialization(request.getSpecialization());
        }
        if (request.getExperienceYears() != null) {
            trainer.setExperienceYears(request.getExperienceYears());
        }
        if (request.getCertification() != null) {
            trainer.setCertification(request.getCertification());
        }
        if (request.getJoiningDate() != null) {
            trainer.setJoiningDate(request.getJoiningDate());
        }
        if (request.getSalary() != null) {
            if (actor.getRole() != GymRoles.OWNER) {
                throw new IllegalArgumentException("Only OWNER can update salary");
            }
            trainer.setSalary(request.getSalary());
        }
        return toResponse(trainerRepository.save(trainer), actor.getRole());
    }

    @Transactional
    public TrainerResponse updateStatus(
            UUID trainerId, UpdateTrainerStatusRequest request, User currentUser) {
        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found"));
        GymUser actor = requireOwnerOrManager(trainer.getGym().getGymId(), currentUser);
        trainer.setEmploymentStatus(request.getEmploymentStatus());
        // Soft-deactivate gym membership for this trainer (optional but useful)
        if (trainer.getUser() != null) {
            gymUserRepository
                    .findByGym_GymIdAndUser_UserId(
                            trainer.getGym().getGymId(), trainer.getUser().getUserId())
                    .ifPresent(gu -> {
                        if (gu.getRole() == GymRoles.TRAINER) {
                            gu.setStatus(
                                    "ACTIVE".equals(request.getEmploymentStatus())
                                            ? "ACTIVE"
                                            : "INACTIVE");
                        }
                    });
        }
        return toResponse(trainerRepository.save(trainer), actor.getRole());
    }

    private GymUser requireOwnerOrManager(UUID gymId, User currentUser) {
        GymUser gymUser = gymUserRepository
                .findByGym_GymIdAndUser_UserIdAndStatus(
                        gymId, currentUser.getUserId(), "ACTIVE")
                .orElseThrow(() -> new IllegalArgumentException(
                        "You do not belong to this gym"));
        if (gymUser.getRole() != GymRoles.OWNER
                && gymUser.getRole() != GymRoles.MANAGER) {
            throw new IllegalArgumentException(
                    "Only OWNER or MANAGER can manage trainers");
        }
        return gymUser;
    }
    
    private TrainerResponse toResponse(Trainer trainer, GymRoles viewerRole) {
        TrainerResponse response = new TrainerResponse();
        response.setTrainerId(trainer.getTrainerId());
        response.setGymId(trainer.getGym().getGymId());
        response.setBranchId(trainer.getBranch().getBranchId());
        response.setBranchName(trainer.getBranch().getBranchName());
        if (trainer.getUser() != null) {
            response.setUserId(trainer.getUser().getUserId());
            response.setFirstName(trainer.getUser().getFirstName());
            response.setLastName(trainer.getUser().getLastName());
            response.setEmail(trainer.getUser().getEmail());
            response.setPhoneNumber(trainer.getUser().getPhoneNumber());
        }
        response.setSpecialization(trainer.getSpecialization());
        response.setExperienceYears(trainer.getExperienceYears());
        response.setCertification(trainer.getCertification());
        response.setJoiningDate(trainer.getJoiningDate());
        response.setEmploymentStatus(trainer.getEmploymentStatus());
        if (viewerRole == GymRoles.OWNER) {
            response.setSalary(trainer.getSalary());
        } else {
            response.setSalary(null);
        }
        return response;
    }
}