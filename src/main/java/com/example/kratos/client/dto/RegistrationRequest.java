package com.example.kratos.client.dto;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * Registration Request DTO
 * Payload sent to Kratos to complete registration
 *
 * Note: Kratos expects flattened trait fields like "traits.email", "traits.name.first"
 * This class uses @JsonAnyGetter to flatten the traits map
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationRequest {

    private String method; // "password"

    private String password;

    @JsonIgnore
    private Map<String, Object> traits;

    @JsonProperty("csrf_token")
    private String csrfToken;

    @JsonProperty("transient_payload")
    private Map<String, Object> transientPayload;

    /**
     * Flatten traits to "traits.key" format for Kratos
     */
    @JsonAnyGetter
    public Map<String, Object> getFlattenedTraits() {
        if (traits == null) {
            return Map.of();
        }
        Map<String, Object> flattened = new HashMap<>();
        flattenMap("traits", traits, flattened);
        return flattened;
    }

    private void flattenMap(String prefix, Map<String, Object> map, Map<String, Object> result) {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = prefix + "." + entry.getKey();
            Object value = entry.getValue();

            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> nestedMap = (Map<String, Object>) value;
                flattenMap(key, nestedMap, result);
            } else {
                result.put(key, value);
            }
        }
    }
}
