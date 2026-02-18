package com.example.kratos.controller;

import com.example.kratos.client.KratosClient;
import com.example.kratos.client.dto.Identity;
import com.example.kratos.client.dto.RegistrationFlow;
import com.example.kratos.client.dto.RegistrationResponse;
import com.example.kratos.client.dto.Session;
import com.example.kratos.client.dto.VerificationFlow;
import com.example.kratos.model.UserRegistration;
import com.example.kratos.model.VerificationRequest;
import com.example.kratos.service.RegistrationService;
import com.example.kratos.service.VerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Registration Controller
 *
 * REST API endpoints for user registration
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/registration")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;
    private final VerificationService verificationService;
    private final KratosClient kratosClient;

    /**
     * Initialize a new registration flow
     *
     * GET /api/v1/registration/init
     */
    @GetMapping("/init")
    public ResponseEntity<RegistrationFlow> initializeFlow() {
        log.info("Initializing registration flow");
        RegistrationFlow flow = kratosClient.initializeRegistrationFlow();
        return ResponseEntity.ok(flow);
    }

    /**
     * Register a new user
     *
     * POST /api/v1/registration/register
     *
     * Request Body:
     * {
     *   "email": "user@example.com",
     *   "password": "SecurePass123!",
     *   "firstName": "John",
     *   "lastName": "Doe",
     *   "companyName": "Acme Corp",
     *   "industry": "technology"
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(
            @Valid @RequestBody UserRegistration userRegistration) {

        log.info("Registering user: {}", userRegistration.getEmail());

        try {
            RegistrationResponse response = registrationService.registerUser(userRegistration);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            log.error("Registration failed", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * Get identity by ID
     *
     * GET /api/v1/registration/identity/{id}
     */
    @GetMapping("/identity/{id}")
    public ResponseEntity<Identity> getIdentity(@PathVariable String id) {
        log.info("Fetching identity: {}", id);

        try {
            Identity identity = kratosClient.getIdentity(id);
            return ResponseEntity.ok(identity);

        } catch (Exception e) {
            log.error("Failed to fetch identity", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Verify session
     *
     * GET /api/v1/registration/session
     * Header: X-Session-Token: <token>
     */
    @GetMapping("/session")
    public ResponseEntity<Session> verifySession(
            @RequestHeader("X-Session-Token") String sessionToken) {

        log.info("Verifying session");

        try {
            Session session = kratosClient.verifySession(sessionToken);
            return ResponseEntity.ok(session);

        } catch (Exception e) {
            log.error("Session verification failed", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    /**
     * Initialize email verification flow
     *
     * GET /api/v1/registration/verification/init
     */
    @GetMapping("/verification/init")
    public ResponseEntity<VerificationFlow> initializeVerification() {
        log.info("Initializing verification flow");

        try {
            VerificationFlow flow = verificationService.initializeVerification();
            return ResponseEntity.ok(flow);

        } catch (Exception e) {
            log.error("Failed to initialize verification", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Request verification code to be sent to email
     * 
     * POST /api/v1/registration/verification/request
     * 
     * Request Body:
     * {
     *   "email": "user@example.com"
     * }
     */
    @PostMapping("/verification/request")
    public ResponseEntity<VerificationFlow> requestVerificationCode(
            @RequestBody Map<String, String> request) {

        String email = request.get("email");
        log.info("Requesting verification code for email: {}", email);

        try {
            VerificationFlow result = verificationService.requestVerificationCode(email);

            if (result == null) {
                log.error("Request verification code returned null for email: {}", email);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }

            // Check if code was sent successfully
            if ("sent_email".equals(result.getState())) {
                log.info("Verification code sent successfully to: {}", email);
                return ResponseEntity.ok(result);
            } else {
                log.warn("Unexpected state after requesting code for email: {}, state: {}", 
                        email, result.getState());
                return ResponseEntity.ok(result);
            }

        } catch (Exception e) {
            log.error("Failed to request verification code for: " + email, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * Verify email with code
     *
     * POST /api/v1/registration/verification/verify
     *
     * Request Body:
     * {
     *   "email": "user@example.com",
     *   "code": "123456"
     * }
     */
    @PostMapping("/verification/verify")
    public ResponseEntity<VerificationFlow> verifyEmail(
            @Valid @RequestBody VerificationRequest request) {

        log.info("Verifying email: {}", request.getEmail());

        try {
            VerificationFlow result = verificationService.verifyEmail(request);

            if (result == null) {
                log.error("Verification service returned null for email: {}", request.getEmail());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }

            // Check if verification was successful
            if ("passed_challenge".equals(result.getState())) {
                return ResponseEntity.ok(result);
            } else {
                log.warn("Verification not passed for email: {}, state: {}", request.getEmail(), result.getState());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
            }

        } catch (Exception e) {
            log.error("Email verification failed for: " + request.getEmail(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Kratos Registration Service is running");
    }
}
