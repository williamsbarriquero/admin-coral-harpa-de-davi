package br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WorshipDepartmentListResponse(
        @JsonProperty("id") String id,
        @JsonProperty("name") String name,
        @JsonProperty("active") Boolean active,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt,
        @JsonProperty("deleted_at") Instant deletedAt) {

}
