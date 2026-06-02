package br.com.evoluwill.chd.admin.infrastructure.worshipdepartment;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Component;

import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentJpaEntity;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentRepository;

@Component
public class WorshipDepartmentPostgreSQLGateway implements WorshipDepartmentGateway {

    private final WorshipDepartmentRepository worshipDepartmentRepository;

    public WorshipDepartmentPostgreSQLGateway(final WorshipDepartmentRepository worshipDepartmentRepository) {
        this.worshipDepartmentRepository = Objects.requireNonNull(worshipDepartmentRepository);
    }

    @Override
    public WorshipDepartment create(final WorshipDepartment worshipDepartment) {
        return save(worshipDepartment);
    }

    @Override
    public WorshipDepartment update(final WorshipDepartment worshipDepartment) {
        return save(worshipDepartment);
    }

    @Override
    public void deleteById(final WorshipDepartmentID worshipDepartmentId) {
        final var worshipDepartmentIdValue = worshipDepartmentId.getValue();
        if (this.worshipDepartmentRepository.existsById(worshipDepartmentIdValue)) {
            this.worshipDepartmentRepository.deleteById(worshipDepartmentIdValue);
        }
    }

    @Override
    public List<WorshipDepartment> findAll() {
        return this.worshipDepartmentRepository.findAll().stream()
                .map(WorshipDepartmentJpaEntity::toAggregate)
                .toList();
    }

    @Override
    public Optional<WorshipDepartment> findById(final WorshipDepartmentID anId) {
        return this.worshipDepartmentRepository.findById(anId.getValue())
                .map(WorshipDepartmentJpaEntity::toAggregate);
    }

    @Override
    public Optional<WorshipDepartment> findByName(final String name) {
        return this.worshipDepartmentRepository.findByName(name)
                .map(WorshipDepartmentJpaEntity::toAggregate);
    }

    @Override
    public List<WorshipDepartmentID> existsByIds(final Iterable<WorshipDepartmentID> worshipDepartmentIds) {
        final var ids = StreamSupport.stream(worshipDepartmentIds.spliterator(), false)
                .map(WorshipDepartmentID::getValue)
                .toList();
        return this.worshipDepartmentRepository.existsByIds(ids).stream()
                .map(WorshipDepartmentID::from)
                .toList();
    }

    private WorshipDepartment save(final WorshipDepartment worshipDepartment) {
        return this.worshipDepartmentRepository.save(WorshipDepartmentJpaEntity.from(worshipDepartment))
                .toAggregate();
    }
}
