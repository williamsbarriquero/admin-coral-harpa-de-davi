package br.com.evoluwill.chd.admin.infrastructure.member.models;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import br.com.evoluwill.chd.admin.domain.member.MemberType;

public record MemberListResponse(
        @JsonProperty("id") String id,
        @JsonProperty("name") String name,
        @JsonProperty("phone") String phone,
        @JsonProperty("birth_date") LocalDate birthDate,
        @JsonProperty("active") Boolean active,
        @JsonProperty("type") MemberType type,
        @JsonProperty("worship_departments") List<String> worshipDepartments,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt,
        @JsonProperty("deleted_at") Instant deletedAt) {

}
