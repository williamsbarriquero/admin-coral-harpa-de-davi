package br.com.evoluwill.chd.admin.infrastructure.member.models;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import br.com.evoluwill.chd.admin.domain.member.MemberType;

public record CreateMemberRequest(
        @JsonProperty("name") String name,
        @JsonProperty("phone") String phone,
        @JsonProperty("birth_date") LocalDate birthDate,
        @JsonProperty("active") Boolean active,
        @JsonProperty("type") MemberType type,
        @JsonProperty("worship_departments") List<String> worshipDepartments) {

    public List<String> worshipDepartments() {
        return this.worshipDepartments != null ? this.worshipDepartments : Collections.emptyList();
    }

    public boolean isActive() {
        return this.active != null ? this.active : true;
    }
}
