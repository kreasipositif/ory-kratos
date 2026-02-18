package com.example.kratos.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;
import java.util.List;

/**
 * Session DTO
 * Represents a Kratos session
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Session {

    private String id;

    private Boolean active;

    @JsonProperty("expires_at")
    private Instant expiresAt;

    @JsonProperty("authenticated_at")
    private Instant authenticatedAt;

    @JsonProperty("authenticator_assurance_level")
    private String authenticatorAssuranceLevel;

    @JsonProperty("authentication_methods")
    private List<AuthenticationMethod> authenticationMethods;

    @JsonProperty("issued_at")
    private Instant issuedAt;

    private Identity identity;

    @JsonProperty("tokenized")
    private String tokenized;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AuthenticationMethod {
        private String method;
        private String aal;

        @JsonProperty("completed_at")
        private Instant completedAt;
    }
}
