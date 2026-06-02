package br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CreateWorshipDepartmentRequest(
        @JsonProperty("name") String name,
        @JsonProperty("active") Boolean active) {

    public boolean isActive() {
        return this.active != null ? this.active : true;
    }
}
