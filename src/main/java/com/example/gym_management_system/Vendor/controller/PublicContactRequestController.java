package com.example.gym_management_system.Vendor.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.gym_management_system.Vendor.dto.ContactRequestResponse;
import com.example.gym_management_system.Vendor.dto.CreateContactRequest;
import com.example.gym_management_system.Vendor.service.ContactRequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/public/contact-requests")
public class PublicContactRequestController {

    private final ContactRequestService contactRequestService;

    public PublicContactRequestController(ContactRequestService contactRequestService) {
        this.contactRequestService = contactRequestService;
    }

    @PostMapping
    public ResponseEntity<ContactRequestResponse> create(
            @Valid @RequestBody CreateContactRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(contactRequestService.createPublic(request));
    }
}
