package com.example.gym_management_system.Staff.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gym_management_system.Branch.entity.Branch;
import com.example.gym_management_system.Branch.repository.BranchRepository;
import com.example.gym_management_system.Common.enums.GymRoles;
import com.example.gym_management_system.Common.enums.StaffOperation;
import com.example.gym_management_system.Common.enums.StaffStatus;
import com.example.gym_management_system.Gym.entity.Gym;
import com.example.gym_management_system.Gym.entity.GymUser;
import com.example.gym_management_system.Gym.repository.GymRepository;
import com.example.gym_management_system.Gym.repository.GymUserRepository;
import com.example.gym_management_system.Staff.dto.CreateStaffRequest;
import com.example.gym_management_system.Staff.dto.StaffResponse;
import com.example.gym_management_system.Staff.dto.UpdateStaffRequest;
import com.example.gym_management_system.Staff.dto.UpdateStaffStatusRequest;
import com.example.gym_management_system.Staff.entity.Staff;
import com.example.gym_management_system.Staff.repository.StaffRepository;
import com.example.gym_management_system.User.Entity.User;

@Service
public class StaffService {

    private final StaffRepository staffRepository;
    private final GymRepository gymRepository;
    private final GymUserRepository gymUserRepository;
    private final BranchRepository branchRepository;

    public StaffService(
            StaffRepository staffRepository,
            GymRepository gymRepository,
            GymUserRepository gymUserRepository,
            BranchRepository branchRepository) {
        this.staffRepository = staffRepository;
        this.gymRepository = gymRepository;
        this.gymUserRepository = gymUserRepository;
        this.branchRepository = branchRepository;
    }

    @Transactional
    public StaffResponse create(CreateStaffRequest request, User currentUser) {
        requireOwnerOrManager(request.getGymId(), currentUser);

        Gym gym = gymRepository.findById(request.getGymId())
                .orElseThrow(() -> new IllegalArgumentException("Gym not found"));

        Branch branch = branchRepository
                .findByBranchIdAndGym_GymId(request.getBranchId(), request.getGymId())
                .orElseThrow(() -> new IllegalArgumentException("Branch not found in this gym"));

        if (staffRepository.existsByGym_GymIdAndPhoneNumber(
                gym.getGymId(), request.getPhoneNumber())) {
            throw new IllegalArgumentException(
                    "Staff with this phone number already exists in this gym");
        }

        Staff staff = new Staff();
        staff.setGym(gym);
        staff.setBranch(branch);
        staff.setFirstName(request.getFirstName());
        staff.setLastName(request.getLastName());
        staff.setPhoneNumber(request.getPhoneNumber());
        staff.setEmail(request.getEmail());
        staff.setOperation(request.getOperation());
        staff.setJoiningDate(
                request.getJoiningDate() != null ? request.getJoiningDate() : LocalDate.now());
        staff.setStatus(StaffStatus.ACTIVE);
        staff.setNotes(request.getNotes());

        return toResponse(staffRepository.save(staff));
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> list(
            UUID gymId,
            UUID branchId,
            StaffOperation operation,
            StaffStatus status,
            User currentUser) {

        requireOwnerOrManager(gymId, currentUser);
        return staffRepository.findFiltered(gymId, branchId, operation, status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StaffResponse get(UUID staffId, User currentUser) {
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new IllegalArgumentException("Staff not found"));
        requireOwnerOrManager(staff.getGym().getGymId(), currentUser);
        return toResponse(staff);
    }

    @Transactional
    public StaffResponse update(UUID staffId, UpdateStaffRequest request, User currentUser) {
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new IllegalArgumentException("Staff not found"));

        requireOwnerOrManager(staff.getGym().getGymId(), currentUser);

        Branch branch = branchRepository
                .findByBranchIdAndGym_GymId(request.getBranchId(), staff.getGym().getGymId())
                .orElseThrow(() -> new IllegalArgumentException("Branch not found in this gym"));

        if (staffRepository.existsByGym_GymIdAndPhoneNumberAndStaffIdNot(
                staff.getGym().getGymId(), request.getPhoneNumber(), staff.getStaffId())) {
            throw new IllegalArgumentException(
                    "Staff with this phone number already exists in this gym");
        }

        staff.setBranch(branch);
        staff.setFirstName(request.getFirstName());
        staff.setLastName(request.getLastName());
        staff.setPhoneNumber(request.getPhoneNumber());
        staff.setEmail(request.getEmail());
        staff.setOperation(request.getOperation());
        staff.setNotes(request.getNotes());
        if (request.getJoiningDate() != null) {
            staff.setJoiningDate(request.getJoiningDate());
        }

        return toResponse(staffRepository.save(staff));
    }

    @Transactional
    public StaffResponse updateStatus(
            UUID staffId, UpdateStaffStatusRequest request, User currentUser) {

        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new IllegalArgumentException("Staff not found"));

        requireOwnerOrManager(staff.getGym().getGymId(), currentUser);
        staff.setStatus(request.getStatus());

        return toResponse(staffRepository.save(staff));
    }

    private void requireOwnerOrManager(UUID gymId, User currentUser) {
        GymUser gymUser = gymUserRepository
                .findByGym_GymIdAndUser_UserIdAndStatus(
                        gymId, currentUser.getUserId(), "ACTIVE")
                .orElseThrow(() -> new IllegalArgumentException(
                        "You do not belong to this gym"));

        if (gymUser.getRole() != GymRoles.OWNER
                && gymUser.getRole() != GymRoles.MANAGER) {
            throw new IllegalArgumentException(
                    "Only OWNER or MANAGER can manage staff");
        }
    }

    private StaffResponse toResponse(Staff staff) {
        StaffResponse response = new StaffResponse();
        response.setStaffId(staff.getStaffId());
        response.setGymId(staff.getGym().getGymId());
        response.setBranchId(staff.getBranch().getBranchId());
        response.setBranchName(staff.getBranch().getBranchName());
        response.setFirstName(staff.getFirstName());
        response.setLastName(staff.getLastName());
        response.setPhoneNumber(staff.getPhoneNumber());
        response.setEmail(staff.getEmail());
        response.setOperation(staff.getOperation());
        response.setJoiningDate(staff.getJoiningDate());
        response.setStatus(staff.getStatus());
        response.setNotes(staff.getNotes());
        response.setCreatedAt(staff.getCreatedAt());
        response.setUpdatedAt(staff.getUpdatedAt());
        return response;
    }
}
