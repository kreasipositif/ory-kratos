package com.example.kratos.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Registration Flow DTO
 * Represents a Kratos registration flow response
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RegistrationFlow {

    private String id;

    private String type; // "api" or "browser"

    @JsonProperty("expires_at")
    private Instant expiresAt;

    @JsonProperty("issued_at")
    private Instant issuedAt;

    @JsonProperty("request_url")
    private String requestUrl;

    private UiContainer ui;

    @JsonProperty("oauth2_login_challenge")
    private String oauth2LoginChallenge;

    @JsonProperty("oauth2_login_request")
    private Map<String, Object> oauth2LoginRequest;

    private String state;

    @JsonProperty("transient_payload")
    private Map<String, Object> transientPayload;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class UiContainer {
        private String action;
        private String method;
        private List<UiNode> nodes;
        private List<UiMessage> messages;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class UiMessage {
        private Long id;
        private String text;
        private String type;
        private Map<String, Object> context;
    }
}
