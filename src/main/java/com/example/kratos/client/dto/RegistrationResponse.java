package com.example.kratos.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Registration Response DTO
 * Response after successful registration
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RegistrationResponse {

    private Identity identity;

    private Session session;

    @JsonProperty("session_token")
    private String sessionToken;

    @JsonProperty("continue_with")
    private Object[] continueWith;
}
