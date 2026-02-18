package com.example.kratos.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Identity DTO
 * Represents a Kratos identity
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Identity {

    private String id;

    @JsonProperty("schema_id")
    private String schemaId;

    @JsonProperty("schema_url")
    private String schemaUrl;

    private String state;

    @JsonProperty("state_changed_at")
    private Instant stateChangedAt;

    private Map<String, Object> traits;

    @JsonProperty("verifiable_addresses")
    private List<VerifiableAddress> verifiableAddresses;

    @JsonProperty("recovery_addresses")
    private List<RecoveryAddress> recoveryAddresses;

    @JsonProperty("metadata_public")
    private Map<String, Object> metadataPublic;

    @JsonProperty("metadata_admin")
    private Map<String, Object> metadataAdmin;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class VerifiableAddress {
        private String id;
        private String value;
        private Boolean verified;
        private String via;
        private String status;

        @JsonProperty("verified_at")
        private Instant verifiedAt;

        @JsonProperty("created_at")
        private Instant createdAt;

        @JsonProperty("updated_at")
        private Instant updatedAt;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RecoveryAddress {
        private String id;
        private String value;
        private String via;

        @JsonProperty("created_at")
        private Instant createdAt;

        @JsonProperty("updated_at")
        private Instant updatedAt;
    }
}
