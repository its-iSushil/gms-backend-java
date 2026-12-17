package com.example.gym_management_system.Vendor.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.gym_management_system.Common.enums.ContactRequestStatus;
import com.example.gym_management_system.Common.service.AuthorizationService;
import com.example.gym_management_system.User.Entity.User;
import com.example.gym_management_system.Vendor.dto.ContactRequestResponse;
import com.example.gym_management_system.Vendor.dto.CreateContactRequest;
import com.example.gym_management_system.Vendor.dto.UpdateContactRequestStatusRequest;
import com.example.gym_management_system.Vendor.entity.ContactRequest;
import com.example.gym_management_system.Vendor.repository.ContactRequestRepository;

import jakarta.transaction.Transactional;

@Service
public class ContactRequestService {

    private final ContactRequestRepository contactRequestRepository;
    private final AuthorizationService authorizationService;

    public ContactRequestService(
            ContactRequestRepository contactRequestRepository,
            AuthorizationService authorizationService) {
        this.contactRequestRepository = contactRequestRepository;
        this.authorizationService = authorizationService;
    }

    @Transactional
    public ContactRequestResponse createPublic(CreateContactRequest request) {
        ContactRequest entity = new ContactRequest();
        entity.setOwnerFirstName(request.getOwnerFirstName());
        entity.setOwnerLastName(request.getOwnerLastName());
        entity.setOwnerEmail(request.getOwnerEmail().toLowerCase());
        entity.setOwnerPhone(request.getOwnerPhone());
        entity.setOwnerCity(request.getOwnerCity());
        entity.setOwnerState(request.getOwnerState());
        entity.setOwnerCountry(request.getOwnerCountry());
        entity.setGymName(request.getGymName());
        entity.setGymAddress(request.getGymAddress());
        entity.setGymCity(request.getGymCity());
        entity.setGymState(request.getGymState());
        entity.setGymPhone(request.getGymPhone());
        entity.setGymEmail(request.getGymEmail() != null ? request.getGymEmail().toLowerCase() : null);
        entity.setStatus(ContactRequestStatus.NEW);
        return toResponse(contactRequestRepository.save(entity));
    }

    @Transactional
    public List<ContactRequestResponse> list(User vendor, ContactRequestStatus status, String search) {
        authorizationService.requireVendor(vendor);
        return contactRequestRepository.search(status, search == null ? "" : search.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ContactRequestResponse getById(User vendor, UUID requestId) {
        authorizationService.requireVendor(vendor);
        return toResponse(findOrThrow(requestId));
    }

    @Transactional
    public ContactRequestResponse updateStatus(
            User vendor, UUID requestId, UpdateContactRequestStatusRequest request) {
        authorizationService.requireVendor(vendor);
        ContactRequest entity = findOrThrow(requestId);

        ContactRequestStatus newStatus = request.getStatus();
        if (newStatus != ContactRequestStatus.IN_REVIEW
                && newStatus != ContactRequestStatus.REJECTED) {
            throw new IllegalArgumentException("Status must be IN_REVIEW or REJECTED");
        }
        if (entity.getStatus() == ContactRequestStatus.CONVERTED) {
            throw new IllegalArgumentException("Converted requests cannot be updated");
        }
        if (newStatus == ContactRequestStatus.REJECTED
                && (request.getRejectionReason() == null || request.getRejectionReason().isBlank())) {
            throw new IllegalArgumentException("Rejection reason is required");
        }

        entity.setStatus(newStatus);
        entity.setHandledBy(vendor);
        if (request.getNotes() != null) {
            entity.setNotes(request.getNotes());
        }
        if (newStatus == ContactRequestStatus.REJECTED) {
            entity.setRejectionReason(request.getRejectionReason());
        }
        return toResponse(contactRequestRepository.save(entity));
    }

    public ContactRequest findOrThrow(UUID requestId) {
        return contactRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Contact request not found"));
    }

    public ContactRequestResponse toResponse(ContactRequest entity) {
        ContactRequestResponse response = new ContactRequestResponse();
        response.setRequestId(entity.getRequestId());
        response.setOwnerFirstName(entity.getOwnerFirstName());
        response.setOwnerLastName(entity.getOwnerLastName());
        response.setOwnerEmail(entity.getOwnerEmail());
        response.setOwnerPhone(entity.getOwnerPhone());
        response.setOwnerCity(entity.getOwnerCity());
        response.setOwnerState(entity.getOwnerState());
        response.setOwnerCountry(entity.getOwnerCountry());
        response.setGymName(entity.getGymName());
        response.setGymAddress(entity.getGymAddress());
        response.setGymCity(entity.getGymCity());
        response.setGymState(entity.getGymState());
        response.setGymPhone(entity.getGymPhone());
        response.setGymEmail(entity.getGymEmail());
        response.setStatus(entity.getStatus().name());
        response.setNotes(entity.getNotes());
        response.setRejectionReason(entity.getRejectionReason());
        response.setHandledByUserId(
                entity.getHandledBy() != null ? entity.getHandledBy().getUserId() : null);
        response.setConvertedGymId(
                entity.getConvertedGym() != null ? entity.getConvertedGym().getGymId() : null);
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}
