package br.com.evoluwill.chd.admin.infrastructure.worshipservice.models;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WorshipServiceResponse(
        @JsonProperty("id") String id,
        @JsonProperty("description") String description,
        @JsonProperty("active") Boolean active,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt,
        @JsonProperty("deleted_at") Instant deletedAt) {
}
