package com.example.gym_management_system.Vendor.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateContactRequest {

    @NotBlank
    @Size(max = 100)
    private String ownerFirstName;

    @NotBlank
    @Size(max = 100)
    private String ownerLastName;

    @NotBlank
    @Email
    @Size(max = 150)
    private String ownerEmail;

    @Size(max = 20)
    private String ownerPhone;

    @Size(max = 100)
    private String ownerCity;

    @Size(max = 100)
    private String ownerState;

    @Size(max = 100)
    private String ownerCountry;

    @NotBlank
    @Size(max = 200)
    private String gymName;

    private String gymAddress;

    @Size(max = 100)
    private String gymCity;

    @Size(max = 100)
    private String gymState;

    @Size(max = 20)
    private String gymPhone;

    @Email
    @Size(max = 150)
    private String gymEmail;
}
