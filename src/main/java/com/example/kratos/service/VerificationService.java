package com.example.kratos.service;

import com.example.kratos.client.KratosClient;
import com.example.kratos.client.dto.VerificationFlow;
import com.example.kratos.model.VerificationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Verification Service
 *
 * Business logic for email verification
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationService {

    private final KratosClient kratosClient;

    /**
     * Initialize email verification flow
     *
     * @return VerificationFlow
     */
    public VerificationFlow initializeVerification() {
        log.info("Initializing email verification");
        return kratosClient.initializeVerificationFlow();
    }

    /**
     * Request verification code to be sent to email
     * Step 1: Kratos will send a verification code to the provided email
     *
     * @param email Email address to send verification code to
     * @return VerificationFlow with state "sent_email" and flow ID for step 2
     */
    public VerificationFlow requestVerificationCode(String email) {
        log.info("Requesting verification code for email: {}", email);
        
        // Step 1: Initialize verification flow
        VerificationFlow flow = kratosClient.initializeVerificationFlow();
        
        if (flow == null || flow.getId() == null) {
            log.error("Failed to initialize verification flow - flow is null or has no ID");
            throw new RuntimeException("Failed to initialize verification flow");
        }
        
        log.info("Verification flow initialized with ID: {}", flow.getId());

        // Step 2: Request verification code to be sent
        VerificationFlow result = kratosClient.requestVerificationCode(flow.getId(), email);
        
        if (result == null) {
            log.error("Request verification code returned null for email: {}", email);
            throw new RuntimeException("Request verification code returned null");
        }

        log.info("Verification code sent to: {}, state: {}, flow ID: {}", email, result.getState(), result.getId());
        return result;
    }

    /**
     * Verify email using code
     * IMPORTANT: Use the flow ID returned from requestVerificationCode()
     *
     * @param flowId Flow ID from requestVerificationCode response
     * @param email User email
     * @param code Verification code from email
     * @return VerificationFlow with result
     */
    public VerificationFlow verifyEmailWithFlowId(String flowId, String email, String code) {
        log.info("Starting email verification for: {} with flow ID: {}", email, flowId);

        // Submit verification code using the same flow ID
        VerificationFlow result = kratosClient.submitVerificationCode(flowId, email, code);
        
        if (result == null) {
            log.error("Verification submission returned null for email: {}", email);
            throw new RuntimeException("Verification submission returned null");
        }

        log.info("Email verification completed for: {}, state: {}", email, result.getState());
        return result;
    }

    /**
     * Verify email using code (legacy method - creates new flow)
     *
     * @param request Verification request with email and code
     * @return VerificationFlow with result
     */
    public VerificationFlow verifyEmail(VerificationRequest request) {
        log.info("Starting email verification for: {}", request.getEmail());
        
        // Step 1: Initialize verification flow
        VerificationFlow flow = kratosClient.initializeVerificationFlow();
        
        if (flow == null || flow.getId() == null) {
            log.error("Failed to initialize verification flow - flow is null or has no ID");
            throw new RuntimeException("Failed to initialize verification flow");
        }
        
        log.info("Verification flow initialized with ID: {}", flow.getId());

        // Step 2: Submit verification code
        VerificationFlow result = kratosClient.submitVerificationCode(
                flow.getId(),
                request.getEmail(),
                request.getCode()
        );
        
        if (result == null) {
            log.error("Verification submission returned null for email: {}", request.getEmail());
            throw new RuntimeException("Verification submission returned null");
        }

        log.info("Email verification completed for: {}, state: {}", request.getEmail(), result.getState());
        return result;
    }
}
