package br.com.evoluwill.chd.admin.infrastructure.member;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.StreamSupport;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;
import br.com.evoluwill.chd.admin.infrastructure.member.persistence.MemberJpaEntity;
import br.com.evoluwill.chd.admin.infrastructure.member.persistence.MemberRepository;
import br.com.evoluwill.chd.admin.infrastructure.utils.SpecificationUtils;

@Component
public class MemberPostgreSQLGateway implements MemberGateway {

    private final MemberRepository memberRepository;

    public MemberPostgreSQLGateway(final MemberRepository memberRepository) {
        this.memberRepository = Objects.requireNonNull(memberRepository);
    }

    @Override
    public Member create(final Member member) {
        return save(member);
    }

    @Override
    public void deleteById(final MemberID memberId) {
        final var memberIdValue = memberId.getValue();
        if (this.memberRepository.existsById(memberIdValue)) {
            this.memberRepository.deleteById(memberIdValue);
        }
    }

    @Override
    public Optional<Member> findById(final MemberID anId) {
        return this.memberRepository.findById(anId.getValue())
                .map(MemberJpaEntity::toAggregate);
    }

    @Override
    public Member update(final Member member) {
        return save(member);
    }

    @Override
    public Pagination<Member> findAll(final SearchQuery query) {
        final var page = PageRequest.of(
                query.page(),
                query.perPage(),
                Sort.by(Sort.Direction.fromString(query.direction()), query.sort()));

        final var specification = Optional.ofNullable(query.terms())
                .filter(str -> !str.isBlank())
                .map(this::assembleSpecification)
                .orElse(null);

        final var pageResult = specification != null
                ? this.memberRepository.findAll(specification, page)
                : this.memberRepository.findAll(page);

        return new Pagination<>(
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.map(MemberJpaEntity::toAggregate).toList());
    }

    @Override
    public List<MemberID> existsByIds(final Iterable<MemberID> memberIDS) {
        final var ids = StreamSupport.stream(memberIDS.spliterator(), false)
                .map(MemberID::getValue)
                .toList();
        return this.memberRepository.existsByIds(ids).stream()
                .map(MemberID::from)
                .toList();
    }

    private Member save(final Member member) {
        return this.memberRepository.save(MemberJpaEntity.from(member))
                .toAggregate();
    }

    private Specification<MemberJpaEntity> assembleSpecification(final String terms) {
        final Specification<MemberJpaEntity> byName = SpecificationUtils.like("name", terms);
        final Specification<MemberJpaEntity> byBirthDate = SpecificationUtils.likeLocalDate("birthDate", terms);
        return byName.or(byBirthDate);
    }
}
