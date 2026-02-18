package com.example.kratos.client;

import com.example.kratos.client.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Kratos API Client
 *
 * Provides methods to interact with Kratos Public and Admin APIs.
 * Uses RestClient with virtual threads for optimal performance.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KratosClient {

    @Qualifier("kratosPublicClient")
    private final RestClient kratosPublicClient;

    @Qualifier("kratosAdminClient")
    private final RestClient kratosAdminClient;

    /**
     * Initialize a new registration flow
     *
     * @return RegistrationFlow containing form fields and flow ID
     */
    public RegistrationFlow initializeRegistrationFlow() {
        log.info("Initializing registration flow");

        try {
            RegistrationFlow flow = kratosPublicClient
                    .get()
                    .uri("/self-service/registration/api")
                    .retrieve()
                    .body(RegistrationFlow.class);

            log.info("Registration flow initialized: {}", flow.getId());
            return flow;
        } catch (Exception e) {
            log.error("Failed to initialize registration flow", e);
            throw e;
        }
    }

    /**
     * Submit registration data to complete registration
     *
     * @param flowId Flow ID from initialization
     * @param email User email
     * @param password User password
     * @param traits Additional user traits
     * @return RegistrationResponse with identity and session
     */
    public RegistrationResponse submitRegistration(String flowId, String email,
                                                   String password, Map<String, Object> traits) {
        log.info("Submitting registration for flow: {}", flowId);

        // Ensure email is in traits
        traits.put("email", email);

        RegistrationRequest request = RegistrationRequest.builder()
                .method("password")
                .password(password)
                .traits(traits)
                .build();

        try {
            RegistrationResponse response = kratosPublicClient
                    .post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/self-service/registration")
                            .queryParam("flow", flowId)
                            .build())
                    .body(request)
                    .retrieve()
                    .body(RegistrationResponse.class);

            log.info("Registration successful. Identity ID: {}",
                    response.getIdentity().getId());
            return response;
        } catch (Exception e) {
            log.error("Registration failed", e);
            throw e;
        }
    }

    /**
     * Get identity by ID (using Admin API)
     *
     * @param identityId Identity ID
     * @return Identity object
     */
    public Identity getIdentity(String identityId) {
        log.info("Fetching identity: {}", identityId);

        try {
            Identity identity = kratosAdminClient
                    .get()
                    .uri("/admin/identities/{id}", identityId)
                    .retrieve()
                    .body(Identity.class);

            log.info("Identity retrieved: {}", identity.getId());
            return identity;
        } catch (Exception e) {
            log.error("Failed to retrieve identity", e);
            throw e;
        }
    }

    /**
     * Verify session using session token
     *
     * @param sessionToken Session token from registration
     * @return Session object
     */
    public Session verifySession(String sessionToken) {
        log.info("Verifying session");

        try {
            Session session = kratosPublicClient
                    .get()
                    .uri("/sessions/whoami")
                    .header("X-Session-Token", sessionToken)
                    .retrieve()
                    .body(Session.class);

            log.info("Session verified for identity: {}",
                    session.getIdentity().getId());
            return session;
        } catch (Exception e) {
            log.error("Session verification failed", e);
            throw e;
        }
    }

    /**
     * Initialize a new verification flow
     *
     * @return VerificationFlow containing form fields and flow ID
     */
    public VerificationFlow initializeVerificationFlow() {
        log.info("Initializing verification flow");

        try {
            VerificationFlow flow = kratosPublicClient
                    .get()
                    .uri("/self-service/verification/api")
                    .retrieve()
                    .body(VerificationFlow.class);

            log.info("Verification flow initialized: {}", flow.getId());
            return flow;
        } catch (Exception e) {
            log.error("Failed to initialize verification flow", e);
            throw e;
        }
    }

    /**
     * Request verification code to be sent to email
     * This is the first step: Kratos will send a verification code to the email
     *
     * @param flowId Flow ID from initialization
     * @param email User email to send verification code to
     * @return VerificationFlow with state "sent_email"
     */
    public VerificationFlow requestVerificationCode(String flowId, String email) {
        log.info("Requesting verification code for flow: {} and email: {}", flowId, email);

        Map<String, Object> request = Map.of(
                "method", "code",
                "email", email
        );

        try {
            log.info("Request verification code payload: {}", request);
            
            // Use toEntity to get full response including error details
            var responseEntity = kratosPublicClient
                    .post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/self-service/verification")
                            .queryParam("flow", flowId)
                            .build())
                    .body(request)
                    .retrieve()
                    .toEntity(VerificationFlow.class);

            VerificationFlow response = responseEntity.getBody();
            
            if (response == null) {
                log.error("Request verification code returned null response for email: {}. Status: {}", 
                        email, responseEntity.getStatusCode());
                throw new RuntimeException("Request verification code returned null response. Status: " 
                        + responseEntity.getStatusCode());
            }

            log.info("Verification code request successful for email: {}, state: {}", email, response.getState());
            return response;
        } catch (org.springframework.web.client.RestClientException e) {
            log.error("Failed to request verification code for email: {}, flow: {}. Error: {}", 
                    email, flowId, e.getMessage(), e);
            throw new RuntimeException("Failed to request verification code: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error requesting verification code for email: {}, flow: {}", 
                    email, flowId, e);
            throw e;
        }
    }

    /**
     * Submit verification code to verify email
     * This is the second step: Submit the code received via email
     *
     * @param flowId Flow ID from the previous step
     * @param email User email
     * @param code Verification code from email
     * @return VerificationFlow with result
     */
    public VerificationFlow submitVerificationCode(String flowId, String email, String code) {
        log.info("Submitting verification code for flow: {}", flowId);

        Map<String, Object> request = Map.of(
                "method", "code",
                "email", email,
                "code", code
        );

        try {
            log.info("Submit verification code payload: {}", request);
            
            // Use toEntity to get full response including status
            var responseEntity = kratosPublicClient
                    .post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/self-service/verification")
                            .queryParam("flow", flowId)
                            .build())
                    .body(request)
                    .retrieve()
                    .toEntity(VerificationFlow.class);

            VerificationFlow response = responseEntity.getBody();
            int statusCode = responseEntity.getStatusCode().value();
            
            // Handle redirect responses (3xx) - typically means success in browser flow
            if (statusCode >= 300 && statusCode < 400) {
                log.info("Received redirect response ({}). Fetching verification flow to check status", statusCode);
                // Re-fetch the flow to get the current state
                return initializeVerificationFlow();
            }
            
            if (response == null) {
                log.error("Verification returned null response for email: {}. Status: {}", 
                        email, statusCode);
                throw new RuntimeException("Verification returned null response. Status: " 
                        + statusCode + ". This might indicate the flow is configured for browser mode instead of API mode.");
            }

            log.info("Verification response received for email: {}, state: {}", email, response.getState());
            return response;
        } catch (org.springframework.web.client.RestClientException e) {
            log.error("Failed to submit verification code for email: {}, flow: {}. Error: {}", 
                    email, flowId, e.getMessage(), e);
            throw new RuntimeException("Failed to submit verification code: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error submitting verification code for email: {}, flow: {}", 
                    email, flowId, e);
            throw e;
        }
    }
}
