package com.example.gym_management_system.Vendor.dto;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateVendorGymRequest {

    private UUID contactRequestId;

    @NotNull
    @Valid
    private GymDetails gym;

    @NotNull
    @Valid
    private OwnerDetails owner;

    @Getter
    @Setter
    public static class GymDetails {
        @NotBlank
        @Size(max = 200)
        private String gymName;

        @NotBlank
        @Email
        @Size(max = 150)
        private String email;

        @Size(max = 20)
        private String phoneNumber;

        private String address;

        @Size(max = 100)
        private String city;

        @Size(max = 100)
        private String state;

        @Size(max = 100)
        private String country;

        @Size(max = 15)
        private String pincode;
    }

    @Getter
    @Setter
    public static class OwnerDetails {
        @NotBlank
        @Size(max = 100)
        private String firstName;

        @NotBlank
        @Size(max = 100)
        private String lastName;

        @NotBlank
        @Email
        @Size(max = 150)
        private String email;

        @Size(max = 20)
        private String phoneNumber;

        @Size(max = 100)
        private String city;

        @Size(max = 100)
        private String state;
    }
}
