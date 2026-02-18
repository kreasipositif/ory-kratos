package com.example.kratos.service;

import com.example.kratos.client.KratosClient;
import com.example.kratos.client.dto.RegistrationFlow;
import com.example.kratos.client.dto.RegistrationResponse;
import com.example.kratos.model.UserRegistration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Registration Service
 *
 * Business logic for user registration
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final KratosClient kratosClient;

    /**
     * Register a new user with email and password
     *
     * @param userRegistration User registration data
     * @return RegistrationResponse from Kratos
     */
    public RegistrationResponse registerUser(UserRegistration userRegistration) {
        // Step 1: Initialize registration flow
        RegistrationFlow flow = kratosClient.initializeRegistrationFlow();

        // Step 2: Prepare traits
        Map<String, Object> traits = new HashMap<>();
        traits.put("email", userRegistration.getEmail());

        // Add name if provided
        if (userRegistration.getFirstName() != null || userRegistration.getLastName() != null) {
            Map<String, Object> name = new HashMap<>();
            if (userRegistration.getFirstName() != null) {
                name.put("first", userRegistration.getFirstName());
            }
            if (userRegistration.getLastName() != null) {
                name.put("last", userRegistration.getLastName());
            }
            traits.put("name", name);
        }

        // Add company info if provided
        if (userRegistration.getCompanyName() != null || userRegistration.getIndustry() != null) {
            Map<String, Object> company = new HashMap<>();
            if (userRegistration.getCompanyName() != null) {
                company.put("name", userRegistration.getCompanyName());
            }
            if (userRegistration.getIndustry() != null) {
                company.put("industry", userRegistration.getIndustry());
            }
            if (userRegistration.getCompanySize() != null) {
                company.put("size", userRegistration.getCompanySize());
            }
            traits.put("company", company);
        }

        // Step 3: Submit registration
        RegistrationResponse response = kratosClient.submitRegistration(
                flow.getId(),
                userRegistration.getEmail(),
                userRegistration.getPassword(),
                traits
        );

        log.info("User registered successfully: {}", response.getIdentity().getId());

        return response;
    }
}
