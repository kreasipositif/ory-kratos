package com.example.kratos.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User Registration Model
 *
 * Request model for user registration endpoint
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistration {

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    private String firstName;

    private String lastName;

    private String phone;

    private String companyName;

    private String industry;

    private String companySize;

    private String city;

    private String country;

    private Boolean newsletter;

    private String signupSource;
}
