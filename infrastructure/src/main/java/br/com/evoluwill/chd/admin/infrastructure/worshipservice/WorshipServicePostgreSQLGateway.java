package br.com.evoluwill.chd.admin.infrastructure.worshipservice;

import java.util.Objects;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceID;
import br.com.evoluwill.chd.admin.infrastructure.utils.SpecificationUtils;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence.WorshipServiceJpaEntity;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence.WorshipServiceRepository;

@Component
public class WorshipServicePostgreSQLGateway implements WorshipServiceGateway {

    private static final Specification<WorshipServiceJpaEntity> ACTIVE_ONLY =
            (root, criteriaQuery, criteriaBuilder) -> criteriaBuilder.isTrue(root.get("active"));

    private final WorshipServiceRepository worshipServiceRepository;

    public WorshipServicePostgreSQLGateway(final WorshipServiceRepository worshipServiceRepository) {
        this.worshipServiceRepository = Objects.requireNonNull(worshipServiceRepository);
    }

    @Override
    public WorshipService create(final WorshipService worshipService) {
        return save(worshipService);
    }

    @Override
    public WorshipService update(final WorshipService worshipService) {
        return save(worshipService);
    }

    @Override
    public Optional<WorshipService> findById(final WorshipServiceID anId) {
        return this.worshipServiceRepository.findById(anId.getValue())
                .map(WorshipServiceJpaEntity::toAggregate);
    }

    @Override
    public Pagination<WorshipService> findAll(final SearchQuery query) {
        final var page = PageRequest.of(
                query.page(),
                query.perPage(),
                Sort.by(Sort.Direction.fromString(query.direction()), query.sort()));

        Specification<WorshipServiceJpaEntity> specification = ACTIVE_ONLY;

        if (query.terms() != null && !query.terms().isBlank()) {
            specification = specification.and(SpecificationUtils.like("description", query.terms()));
        }

        final var pageResult = this.worshipServiceRepository.findAll(specification, page);

        return new Pagination<>(
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.map(WorshipServiceJpaEntity::toAggregate).toList());
    }

    private WorshipService save(final WorshipService worshipService) {
        return this.worshipServiceRepository.save(WorshipServiceJpaEntity.from(worshipService))
                .toAggregate();
    }
}
