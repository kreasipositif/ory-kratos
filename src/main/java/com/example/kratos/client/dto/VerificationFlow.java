package com.example.kratos.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Verification Flow DTO
 * Represents an email verification flow
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VerificationFlow {

    private String id;

    private String type; // "api" or "browser"

    @JsonProperty("expires_at")
    private String expiresAt;

    @JsonProperty("issued_at")
    private String issuedAt;

    @JsonProperty("request_url")
    private String requestUrl;

    private UiContainer ui;

    private String state; // "choose_method", "sent_email", "passed_challenge"

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class UiContainer {
        private String action;
        private String method;
        private List<UiNode> nodes;
        private List<Map<String, Object>> messages;
    }
}
