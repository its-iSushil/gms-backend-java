package com.example.gym_management_system.Vendor.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.gym_management_system.Auth.service.EmailService;
import com.example.gym_management_system.Common.enums.ContactRequestStatus;
import com.example.gym_management_system.Common.enums.GymRoles;
import com.example.gym_management_system.Common.enums.GymStatus;
import com.example.gym_management_system.Common.enums.UserStatus;
import com.example.gym_management_system.Common.service.AuthorizationService;
import com.example.gym_management_system.Gym.entity.Gym;
import com.example.gym_management_system.Gym.entity.GymUser;
import com.example.gym_management_system.Gym.repository.GymRepository;
import com.example.gym_management_system.Gym.repository.GymUserRepository;
import com.example.gym_management_system.User.Entity.User;
import com.example.gym_management_system.User.Repository.UserRepository;
import com.example.gym_management_system.Vendor.dto.CreateVendorGymRequest;
import com.example.gym_management_system.Vendor.dto.VendorGymResponse;
import com.example.gym_management_system.Vendor.entity.ContactRequest;
import com.example.gym_management_system.Vendor.repository.ContactRequestRepository;

import jakarta.transaction.Transactional;

@Service
public class VendorGymService {

    private final GymRepository gymRepository;
    private final GymUserRepository gymUserRepository;
    private final UserRepository userRepository;
    private final ContactRequestRepository contactRequestRepository;
    private final InviteService inviteService;
    private final EmailService emailService;
    private final AuthorizationService authorizationService;

    public VendorGymService(
            GymRepository gymRepository,
            GymUserRepository gymUserRepository,
            UserRepository userRepository,
            ContactRequestRepository contactRequestRepository,
            InviteService inviteService,
            EmailService emailService,
            AuthorizationService authorizationService) {
        this.gymRepository = gymRepository;
        this.gymUserRepository = gymUserRepository;
        this.userRepository = userRepository;
        this.contactRequestRepository = contactRequestRepository;
        this.inviteService = inviteService;
        this.emailService = emailService;
        this.authorizationService = authorizationService;
    }

    @Transactional
    public VendorGymResponse createGymAndOwner(User vendor, CreateVendorGymRequest request) {
        authorizationService.requireVendor(vendor);

        CreateVendorGymRequest.OwnerDetails ownerDetails = request.getOwner();
        CreateVendorGymRequest.GymDetails gymDetails = request.getGym();
        String ownerEmail = ownerDetails.getEmail().toLowerCase();

        if (userRepository.existsByEmail(ownerEmail)) {
            throw new IllegalArgumentException("Owner email already registered");
        }
        if (gymDetails.getCity() != null
                && gymRepository.existsByGymNameIgnoreCaseAndCityIgnoreCase(
                        gymDetails.getGymName(), gymDetails.getCity())) {
            throw new IllegalArgumentException("A gym with this name already exists in that city");
        }

        ContactRequest contactRequest = null;
        if (request.getContactRequestId() != null) {
            contactRequest = contactRequestRepository.findById(request.getContactRequestId())
                    .orElseThrow(() -> new IllegalArgumentException("Contact request not found"));
            if (contactRequest.getStatus() == ContactRequestStatus.CONVERTED) {
                throw new IllegalArgumentException("Contact request already converted");
            }
            if (contactRequest.getStatus() == ContactRequestStatus.REJECTED) {
                throw new IllegalArgumentException("Rejected contact request cannot be converted");
            }
        }

        User owner = new User();
        owner.setFirstName(ownerDetails.getFirstName());
        owner.setLastName(ownerDetails.getLastName());
        owner.setEmail(ownerEmail);
        owner.setPhoneNumber(ownerDetails.getPhoneNumber());
        owner.setPasswordHash(null);
        owner.setActive(true);
        owner.setEmailVerified(false);
        owner.setPlatformRole(null);
        owner.setStatus(UserStatus.INVITED);
        owner.setGymId(null);
        owner = userRepository.save(owner);

        Gym gym = new Gym();
        gym.setGymName(gymDetails.getGymName());
        gym.setOwner(owner);
        gym.setEmail(gymDetails.getEmail().toLowerCase());
        gym.setPhoneNumber(gymDetails.getPhoneNumber());
        gym.setAddress(gymDetails.getAddress());
        gym.setCity(gymDetails.getCity());
        gym.setState(gymDetails.getState());
        gym.setCountry(gymDetails.getCountry());
        gym.setPincode(gymDetails.getPincode());
        gym.setStatus(GymStatus.PENDING_OWNER_ACTIVATION.name());
        gym = gymRepository.save(gym);

        owner.setGymId(gym.getGymId());
        userRepository.save(owner);

        GymUser gymUser = new GymUser();
        gymUser.setGym(gym);
        gymUser.setUser(owner);
        gymUser.setRole(GymRoles.OWNER);
        gymUser.setStatus("ACTIVE");
        gymUserRepository.save(gymUser);

        if (contactRequest != null) {
            contactRequest.setStatus(ContactRequestStatus.CONVERTED);
            contactRequest.setConvertedGym(gym);
            contactRequest.setHandledBy(vendor);
            contactRequestRepository.save(contactRequest);
        }

        String rawToken = inviteService.createInvite(owner, vendor);
        boolean emailSent = true;
        try {
            emailService.sendOwnerInvite(
                    owner.getEmail(),
                    owner.getFirstName(),
                    gym.getGymName(),
                    rawToken,
                    inviteService.getInviteExpiryHours());
        } catch (RuntimeException ex) {
            emailSent = false;
        }

        return toResponse(gym, owner, emailSent);
    }

    @Transactional
    public List<VendorGymResponse> listGyms(User vendor) {
        authorizationService.requireVendor(vendor);
        return gymRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(gym -> toResponse(gym, gym.getOwner(), false))
                .toList();
    }

    @Transactional
    public VendorGymResponse getGym(User vendor, UUID gymId) {
        authorizationService.requireVendor(vendor);
        Gym gym = gymRepository.findById(gymId)
                .orElseThrow(() -> new IllegalArgumentException("Gym not found"));
        return toResponse(gym, gym.getOwner(), false);
    }

    @Transactional
    public VendorGymResponse resendOwnerInvite(User vendor, UUID gymId) {
        authorizationService.requireVendor(vendor);
        Gym gym = gymRepository.findById(gymId)
                .orElseThrow(() -> new IllegalArgumentException("Gym not found"));
        User owner = gym.getOwner();
        if (owner.getStatus() != UserStatus.INVITED) {
            throw new IllegalArgumentException("Owner has already activated their account");
        }

        String rawToken = inviteService.createInvite(owner, vendor);
        boolean emailSent = true;
        try {
            emailService.sendOwnerInvite(
                    owner.getEmail(),
                    owner.getFirstName(),
                    gym.getGymName(),
                    rawToken,
                    inviteService.getInviteExpiryHours());
        } catch (RuntimeException ex) {
            emailSent = false;
        }
        return toResponse(gym, owner, emailSent);
    }

    private VendorGymResponse toResponse(Gym gym, User owner, boolean inviteEmailSent) {
        VendorGymResponse response = new VendorGymResponse();
        response.setGymId(gym.getGymId());
        response.setGymName(gym.getGymName());
        response.setStatus(gym.getStatus());
        response.setEmail(gym.getEmail());
        response.setPhoneNumber(gym.getPhoneNumber());
        response.setAddress(gym.getAddress());
        response.setCity(gym.getCity());
        response.setState(gym.getState());
        response.setCountry(gym.getCountry());
        response.setPincode(gym.getPincode());
        response.setCreatedAt(gym.getCreatedAt());
        if (owner != null) {
            response.setOwnerUserId(owner.getUserId());
            response.setOwnerEmail(owner.getEmail());
            response.setOwnerFirstName(owner.getFirstName());
            response.setOwnerLastName(owner.getLastName());
            response.setOwnerStatus(owner.getStatus() != null ? owner.getStatus().name() : null);
        }
        response.setInviteEmailSent(inviteEmailSent);
        return response;
    }
}
