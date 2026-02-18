package com.example.kratos.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * UI Node DTO
 * Represents a form field or button in the Kratos UI
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UiNode {

    private String type; // "input", "script", "img", "a", "text"

    private String group; // "default", "password", "oidc", etc.

    private Map<String, Object> attributes;

    private NodeMeta meta;

    private List<Map<String, Object>> messages;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class NodeMeta {
        private Label label;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Label {
        private Long id;
        private String text;
        private String type;
        private Map<String, Object> context;
    }
}
