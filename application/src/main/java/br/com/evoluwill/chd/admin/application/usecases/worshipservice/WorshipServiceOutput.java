package br.com.evoluwill.chd.admin.application.usecases.worshipservice;

import java.time.Instant;

import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;

public record WorshipServiceOutput(
        String id,
        String description,
        boolean active,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt) {

    public static WorshipServiceOutput from(final WorshipService worshipService) {
        return new WorshipServiceOutput(
                worshipService.getId().getValue(),
                worshipService.getDescription(),
                worshipService.isActive(),
                worshipService.getCreatedAt(),
                worshipService.getUpdatedAt(),
                worshipService.getDeletedAt());
    }
}
