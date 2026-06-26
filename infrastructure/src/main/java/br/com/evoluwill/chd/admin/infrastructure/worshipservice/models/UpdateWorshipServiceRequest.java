package br.com.evoluwill.chd.admin.infrastructure.worshipservice.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public record UpdateWorshipServiceRequest(
        @JsonProperty("description") String description) {
}
