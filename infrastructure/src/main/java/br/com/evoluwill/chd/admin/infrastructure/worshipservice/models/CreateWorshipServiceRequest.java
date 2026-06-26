package br.com.evoluwill.chd.admin.infrastructure.worshipservice.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CreateWorshipServiceRequest(
        @JsonProperty("description") String description,
        @JsonProperty("active") Boolean active) {

    public boolean isActive() {
        return this.active != null ? this.active : true;
    }
}
