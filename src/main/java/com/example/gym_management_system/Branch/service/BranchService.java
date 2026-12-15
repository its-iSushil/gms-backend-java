package com.example.gym_management_system.Branch.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.gym_management_system.Branch.dto.AssignManagerRequest;
import com.example.gym_management_system.Branch.dto.BranchResponse;
import com.example.gym_management_system.Branch.dto.CreateBranchRequest;
import com.example.gym_management_system.Branch.entity.Branch;
import com.example.gym_management_system.Branch.entity.BranchUser;
import com.example.gym_management_system.Branch.repository.BranchRepository;
import com.example.gym_management_system.Branch.repository.BranchUserRepository;
import com.example.gym_management_system.Common.enums.GymRoles;
import com.example.gym_management_system.Gym.entity.Gym;
import com.example.gym_management_system.Gym.entity.GymUser;
import com.example.gym_management_system.Gym.repository.GymRepository;
import com.example.gym_management_system.Gym.repository.GymUserRepository;
import com.example.gym_management_system.User.Entity.User;
import com.example.gym_management_system.User.Repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class BranchService {

    private final BranchRepository branchRepository;
    private final BranchUserRepository branchUserRepository;
    private final GymRepository gymRepository;
    private final GymUserRepository gymUserRepository;
    private final UserRepository userRepository;

    public BranchService(
            BranchRepository branchRepository,
            BranchUserRepository branchUserRepository,
            GymRepository gymRepository,
            GymUserRepository gymUserRepository,
            UserRepository userRepository) {
        this.branchRepository = branchRepository;
        this.branchUserRepository = branchUserRepository;
        this.gymRepository = gymRepository;
        this.gymUserRepository = gymUserRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BranchResponse createBranch(CreateBranchRequest request, User currentUser) {
        Gym gym = requireOwnerGym(request.getGymId(), currentUser);
        if (branchRepository.existsByGym_GymIdAndBranchCodeIgnoreCase(
                gym.getGymId(), request.getBranchCode())) {
            throw new IllegalArgumentException("Branch code already exists in this gym");
        }
        if (request.getOpeningTime() != null
                && request.getClosingTime() != null
                && !request.getClosingTime().isAfter(request.getOpeningTime())) {
            throw new IllegalArgumentException("Closing time must be after opening time");
        }
        Branch branch = new Branch();
        branch.setGym(gym);
        branch.setBranchName(request.getBranchName());
        branch.setBranchCode(request.getBranchCode().toUpperCase());
        branch.setEmail(request.getEmail());
        branch.setPhoneNumber(request.getPhoneNumber());
        branch.setAddress(request.getAddress());
        branch.setCity(request.getCity());
        branch.setState(request.getState());
        branch.setPincode(request.getPincode());
        branch.setOpeningTime(request.getOpeningTime());
        branch.setClosingTime(request.getClosingTime());
        branch.setStatus("ACTIVE");
        return toResponse(branchRepository.save(branch));
    }
    @Transactional()
    public List<BranchResponse> listBranches(UUID gymId, User currentUser) {
        requireOwnerGym(gymId, currentUser);
        return branchRepository.findByGym_GymIdOrderByBranchNameAsc(gymId)
                .stream()
                .map(this::toResponse)
                .toList();
    }
    @Transactional()
    public BranchResponse getBranch(UUID branchId, User currentUser) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new IllegalArgumentException("Branch not found"));
        requireOwnerGym(branch.getGym().getGymId(), currentUser);
        return toResponse(branch);
    }
    @Transactional
    public BranchResponse assignManager(
            UUID branchId, AssignManagerRequest request, User currentUser) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new IllegalArgumentException("Branch not found"));
        Gym gym = requireOwnerGym(branch.getGym().getGymId(), currentUser);
        User manager = userRepository.findById(request.getManagerUserId())
                .orElseThrow(() -> new IllegalArgumentException("Manager user not found"));
        // Manager must belong to this gym (or we create gym_users MANAGER)
        GymUser gymUser = gymUserRepository
                .findByGym_GymIdAndUser_UserIdAndStatus(gym.getGymId(), manager.getUserId(), "ACTIVE")
                .orElse(null);
        if (gymUser == null) {
            GymUser newGymUser = new GymUser();
            newGymUser.setGym(gym);
            newGymUser.setUser(manager);
            newGymUser.setRole(GymRoles.MANAGER);
            newGymUser.setStatus("ACTIVE");
            gymUserRepository.save(newGymUser);
        } else if (gymUser.getRole() == GymRoles.OWNER) {
            throw new IllegalArgumentException("Owner cannot be assigned as branch manager");
        } else if (gymUser.getRole() != GymRoles.MANAGER) {
            throw new IllegalArgumentException("User is not a MANAGER in this gym");
        }
        // Deactivate previous active manager assignment for this branch (simple V1)
        branchUserRepository
                .findByBranch_BranchIdAndUser_UserIdAndRoleAndActiveTrue(
                        branchId, manager.getUserId(), GymRoles.MANAGER)
                .ifPresent(existing -> {
                    // already assigned — idempotent
                });
        boolean alreadyAssigned = branchUserRepository
                .findByBranch_BranchIdAndUser_UserIdAndRoleAndActiveTrue(
                        branchId, manager.getUserId(), GymRoles.MANAGER)
                .isPresent();
        if (!alreadyAssigned) {
            BranchUser branchUser = new BranchUser();
            branchUser.setGym(gym);
            branchUser.setBranch(branch);
            branchUser.setUser(manager);
            branchUser.setRole(GymRoles.MANAGER);
            branchUser.setActive(true);
            branchUserRepository.save(branchUser);
        }
        branch.setManager(manager);
        return toResponse(branchRepository.save(branch));
    }
    private Gym requireOwnerGym(UUID gymId, User currentUser) {
        Gym gym = gymRepository.findById(gymId)
                .orElseThrow(() -> new IllegalArgumentException("Gym not found"));
        GymUser gymUser = gymUserRepository
                .findByGym_GymIdAndUser_UserIdAndStatus(gymId, currentUser.getUserId(), "ACTIVE")
                .orElseThrow(() -> new IllegalArgumentException("You do not belong to this gym"));
        if (gymUser.getRole() != GymRoles.OWNER) {
            throw new IllegalArgumentException("Only OWNER can manage branches");
        }
        return gym;
    }
    private BranchResponse toResponse(Branch branch) {
        BranchResponse response = new BranchResponse();
        response.setBranchId(branch.getBranchId());
        response.setGymId(branch.getGym().getGymId());
        response.setBranchName(branch.getBranchName());
        response.setBranchCode(branch.getBranchCode());
        response.setEmail(branch.getEmail());
        response.setPhoneNumber(branch.getPhoneNumber());
        response.setAddress(branch.getAddress());
        response.setCity(branch.getCity());
        response.setState(branch.getState());
        response.setPincode(branch.getPincode());
        response.setManagerUserId(
                branch.getManager() != null ? branch.getManager().getUserId() : null);
        response.setOpeningTime(branch.getOpeningTime());
        response.setClosingTime(branch.getClosingTime());
        response.setStatus(branch.getStatus());
        return response;
    }

}
