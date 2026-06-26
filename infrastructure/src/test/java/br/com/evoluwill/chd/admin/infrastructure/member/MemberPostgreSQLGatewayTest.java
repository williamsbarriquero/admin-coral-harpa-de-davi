package br.com.evoluwill.chd.admin.infrastructure.member;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

import br.com.evoluwill.chd.admin.PostgreSQLGatewayTest;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.infrastructure.member.persistence.MemberJpaEntity;
import br.com.evoluwill.chd.admin.infrastructure.member.persistence.MemberRepository;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.WorshipDepartmentPostgreSQLGateway;
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.PaginationFixture;

@PostgreSQLGatewayTest
class MemberPostgreSQLGatewayTest {

    @Autowired
    private WorshipDepartmentPostgreSQLGateway worshipDepartmentGateway;

    @Autowired
    private MemberPostgreSQLGateway memberGateway;

    @Autowired
    private MemberRepository memberRepository;

    @Test
    @DisplayName("should inject dependencies")
    void testDependenciesInjected() {
        Assertions.assertNotNull(worshipDepartmentGateway);
        Assertions.assertNotNull(memberGateway);
        Assertions.assertNotNull(memberRepository);
    }

    @Test
    @DisplayName("Given a valid member, when calls create, should persist member")
    void testGivenAValidMemberWhenCallsCreateShouldPersistMember() {
        final var coral = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));

        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.of(coral.getId());

        final var aMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType);

        aMember.addWorshipDepartments(expectedWorshipDepartments);

        final var expectedId = aMember.getId();

        Assertions.assertEquals(0, memberRepository.count());

        final var actualMember = memberGateway.create(aMember);

        Assertions.assertEquals(1, memberRepository.count());
        assertMember(
                actualMember,
                expectedId,
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments,
                aMember.getCreatedAt(),
                aMember.getUpdatedAt(),
                aMember.getDeletedAt());

        final var persistedMember = memberRepository.findById(expectedId.getValue()).get();

        Assertions.assertEquals(expectedName, persistedMember.getName());
        Assertions.assertEquals(expectedPhone, persistedMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, persistedMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, persistedMember.isActive());
        Assertions.assertEquals(expectedMemberType, persistedMember.getType());
        Assertions.assertEquals(
                sorted(expectedWorshipDepartments),
                sorted(persistedMember.getWorshipDepartmentIDs()));
        Assertions.assertEquals(aMember.getCreatedAt(), persistedMember.getCreatedAt());
        Assertions.assertEquals(aMember.getUpdatedAt(), persistedMember.getUpdatedAt());
        Assertions.assertNull(persistedMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid member without worship departments, when calls create, should persist member")
    void testGivenAValidMemberWithoutWorshipDepartmentsWhenCallsCreateShouldPersistMember() {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.<WorshipDepartmentID>of();

        final var aMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType);

        final var expectedId = aMember.getId();

        Assertions.assertEquals(0, memberRepository.count());

        final var actualMember = memberGateway.create(aMember);

        Assertions.assertEquals(1, memberRepository.count());
        assertMember(
                actualMember,
                expectedId,
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments,
                aMember.getCreatedAt(),
                aMember.getUpdatedAt(),
                aMember.getDeletedAt());

        final var persistedMember = memberRepository.findById(expectedId.getValue()).get();

        Assertions.assertEquals(expectedWorshipDepartments, persistedMember.getWorshipDepartmentIDs());
    }

    @Test
    @DisplayName("Given a valid member without worship departments, when calls update with worship departments, should persist member")
    void testGivenAValidMemberWithoutWorshipDepartmentsWhenCallsUpdateWithWorshipDepartmentsShouldPersistMember() {
        final var coral = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));
        final var louvor = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_LOUVOR, true));

        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.of(coral.getId(), louvor.getId());

        final var aMember = Member.newMember(
                "Joe",
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType);

        final var expectedId = aMember.getId();

        memberRepository.saveAndFlush(MemberJpaEntity.from(aMember));

        Assertions.assertTrue(aMember.getWorshipDepartments().isEmpty());

        final var actualMember = memberGateway.update(
                Member.with(aMember).update(
                        expectedName,
                        expectedPhone,
                        expectedBirthDate,
                        expectedIsActive,
                        expectedMemberType,
                        expectedWorshipDepartments));

        Assertions.assertEquals(1, memberRepository.count());
        Assertions.assertEquals(expectedId, actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(sorted(expectedWorshipDepartments), sorted(actualMember.getWorshipDepartments()));
        Assertions.assertTrue(aMember.getUpdatedAt().isBefore(actualMember.getUpdatedAt()));

        final var persistedMember = memberRepository.findById(expectedId.getValue()).get();

        Assertions.assertEquals(sorted(expectedWorshipDepartments), sorted(persistedMember.getWorshipDepartmentIDs()));
    }

    @Test
    @DisplayName("Given a valid member with worship departments, when calls update cleaning worship departments, should persist member")
    void testGivenAValidMemberWithWorshipDepartmentsWhenCallsUpdateCleaningWorshipDepartmentsShouldPersistMember() {
        final var coral = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));
        final var louvor = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_LOUVOR, true));

        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.<WorshipDepartmentID>of();

        final var aMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType);

        aMember.addWorshipDepartments(List.of(coral.getId(), louvor.getId()));

        final var expectedId = aMember.getId();

        memberRepository.saveAndFlush(MemberJpaEntity.from(aMember));

        Assertions.assertEquals(2, aMember.getWorshipDepartments().size());

        final var actualMember = memberGateway.update(
                Member.with(aMember).update(
                        expectedName,
                        expectedPhone,
                        expectedBirthDate,
                        expectedIsActive,
                        expectedMemberType,
                        expectedWorshipDepartments));

        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments());

        final var persistedMember = memberRepository.findById(expectedId.getValue()).get();

        Assertions.assertEquals(expectedWorshipDepartments, persistedMember.getWorshipDepartmentIDs());
    }

    @Test
    @DisplayName("Given a valid member inactive, when calls update activating, should persist member")
    void testGivenAValidMemberInactiveWhenCallsUpdateActivatingShouldPersistMember() {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.<WorshipDepartmentID>of();

        final var aMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                false,
                expectedMemberType);

        final var expectedId = aMember.getId();

        memberRepository.saveAndFlush(MemberJpaEntity.from(aMember));

        Assertions.assertFalse(aMember.isActive());
        Assertions.assertNotNull(aMember.getDeletedAt());

        final var actualMember = memberGateway.update(
                Member.with(aMember).update(
                        expectedName,
                        expectedPhone,
                        expectedBirthDate,
                        expectedIsActive,
                        expectedMemberType,
                        expectedWorshipDepartments));

        Assertions.assertTrue(actualMember.isActive());
        Assertions.assertNull(actualMember.getDeletedAt());

        final var persistedMember = memberRepository.findById(expectedId.getValue()).get();

        Assertions.assertTrue(persistedMember.isActive());
        Assertions.assertNull(persistedMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid member active, when calls update inactivating, should persist member")
    void testGivenAValidMemberActiveWhenCallsUpdateInactivatingShouldPersistMember() {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = false;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.<WorshipDepartmentID>of();

        final var aMember = Member.newMember(expectedName, expectedPhone, expectedBirthDate, true, expectedMemberType);
        final var expectedId = aMember.getId();

        memberRepository.saveAndFlush(MemberJpaEntity.from(aMember));

        Assertions.assertTrue(aMember.isActive());
        Assertions.assertNull(aMember.getDeletedAt());

        final var actualMember = memberGateway.update(
                Member.with(aMember)
                        .update(
                                expectedName,
                                expectedPhone,
                                expectedBirthDate,
                                expectedIsActive,
                                expectedMemberType,
                                expectedWorshipDepartments));

        Assertions.assertFalse(actualMember.isActive());
        Assertions.assertNotNull(actualMember.getDeletedAt());

        final var persistedMember = memberRepository.findById(expectedId.getValue()).get();

        Assertions.assertFalse(persistedMember.isActive());
        Assertions.assertNotNull(persistedMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given two members and one persisted, when calls exists by ids, should return persisted i d")
    void testGivenTwoMembersAndOnePersistedWhenCallsExistsByIdsShouldReturnPersistedID() {
        final var aMember = Member.newMember(MemberFixture.NAME, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true,
                MemberType.COMPONENT);

        final var expectedItems = 1;
        final var expectedId = aMember.getId();

        memberRepository.saveAndFlush(MemberJpaEntity.from(aMember));

        final var actualMembers = memberGateway.existsByIds(List.of(TestIdsFixture.memberId(), expectedId));

        Assertions.assertEquals(expectedItems, actualMembers.size());
        Assertions.assertEquals(expectedId.getValue(), actualMembers.get(0).getValue());
    }

    @Test
    @DisplayName("Given a pre persisted member, when calls delete by id, should delete member")
    void testGivenAPrePersistedMemberWhenCallsDeleteByIdShouldDeleteMember() {
        final var aMember = Member.newMember(MemberFixture.NAME, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true,
                MemberType.COMPONENT);

        memberRepository.saveAndFlush(MemberJpaEntity.from(aMember));

        Assertions.assertEquals(1, memberRepository.count());

        memberGateway.deleteById(aMember.getId());

        Assertions.assertEquals(0, memberRepository.count());
    }

    @Test
    @DisplayName("Given an invalid member, when calls delete by id, should return o k")
    void testGivenAnInvalidMemberWhenCallsDeleteByIdShouldReturnOK() {
        Assertions.assertEquals(0, memberRepository.count());

        memberGateway.deleteById(TestIdsFixture.memberId());

        Assertions.assertEquals(0, memberRepository.count());
    }

    @Test
    @DisplayName("Given a pre persisted member, when calls find by id, should return member")
    void testGivenAPrePersistedMemberWhenCallsFindByIdShouldReturnMember() {
        final var coral = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));
        final var louvor = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_LOUVOR, true));

        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.of(coral.getId(), louvor.getId());

        final var aMember = Member.newMember(
                expectedName, expectedPhone, expectedBirthDate, expectedIsActive, expectedMemberType);
        aMember.addWorshipDepartments(expectedWorshipDepartments);

        final var expectedId = aMember.getId();

        memberRepository.saveAndFlush(MemberJpaEntity.from(aMember));

        final var actualMember = memberGateway.findById(expectedId).get();

        assertMember(
                actualMember,
                expectedId,
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments,
                aMember.getCreatedAt(),
                aMember.getUpdatedAt(),
                null);
    }

    @Test
    @DisplayName("Given a invalid member id, when calls find by id, should return empty")
    void testGivenAInvalidMemberIdWhenCallsFindByIdShouldReturnEmpty() {
        final var expectedId = TestIdsFixture.memberId();

        Assertions.assertEquals(0, memberRepository.count());

        final var actualMember = memberGateway.findById(expectedId);

        Assertions.assertTrue(actualMember.isEmpty());
    }

    @Test
    @DisplayName("Given empty members, when call find all, should return empty list")
    void testGivenEmptyMembersWhenCallFindAllShouldReturnEmptyList() {
        final var expectedPage = PaginationFixture.DEFAULT_PAGE;
        final var expectedPerPage = 1;
        final var expectedTerms = "";
        final var expectedSort = PaginationFixture.SORT_NAME;
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;
        final var expectedTotal = 0;

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        final var actualPage = memberGateway.findAll(aQuery);

        Assertions.assertEquals(expectedPage, actualPage.currentPage());
        Assertions.assertEquals(expectedPerPage, actualPage.perPage());
        Assertions.assertEquals(expectedTotal, actualPage.total());
        Assertions.assertEquals(expectedTotal, actualPage.items().size());
    }

    @ParameterizedTest
    @CsvSource({
            "john,0,10,1,1,John Doe",
            "jane,0,10,1,1,Jane Smith",
            "pedr,0,10,1,1,Pedro Santos",
            "1990,0,10,1,1,John Doe",
            "1985,0,10,1,1,Jane Smith", })
    @DisplayName("Given valid term {0}, when calls find all, should return filtered")
    void testGivenAValidTermWhenCallsFindAllShouldReturnFiltered(
            final String expectedTerms,
            final int expectedPage,
            final int expectedPerPage,
            final int expectedItemsCount,
            final long expectedTotal,
            final String expectedMemberName) {
        mockMembers();
        final var expectedSort = PaginationFixture.SORT_NAME;
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        final var actualPage = memberGateway.findAll(aQuery);

        Assertions.assertEquals(expectedPage, actualPage.currentPage());
        Assertions.assertEquals(expectedPerPage, actualPage.perPage());
        Assertions.assertEquals(expectedTotal, actualPage.total());
        Assertions.assertEquals(expectedItemsCount, actualPage.items().size());
        Assertions.assertEquals(expectedMemberName, actualPage.items().get(0).getName());
    }

    @ParameterizedTest
    @CsvSource({
            "name,asc,0,10,5,5,Carlos Oliveira",
            "name,desc,0,10,5,5,Pedro Santos",
            "createdAt,asc,0,10,5,5,John Doe",
            "createdAt,desc,0,10,5,5,Carlos Oliveira", })
    @DisplayName("Given valid sort {0} and direction {1}, when calls find all, should return ordered")
    void testGivenAValidSortAndDirectionWhenCallsFindAllShouldReturnOrdered(
            final String expectedSort,
            final String expectedDirection,
            final int expectedPage,
            final int expectedPerPage,
            final int expectedItemsCount,
            final long expectedTotal,
            final String expectedMemberName) {
        mockMembers();
        final var expectedTerms = "";

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        final var actualPage = memberGateway.findAll(aQuery);

        Assertions.assertEquals(expectedPage, actualPage.currentPage());
        Assertions.assertEquals(expectedPerPage, actualPage.perPage());
        Assertions.assertEquals(expectedTotal, actualPage.total());
        Assertions.assertEquals(expectedItemsCount, actualPage.items().size());
        Assertions.assertEquals(expectedMemberName, actualPage.items().get(0).getName());
    }

    @ParameterizedTest
    @CsvSource({
            "0,2,2,5,Carlos Oliveira;Jane Smith",
            "1,2,2,5,John Doe;Maria Silva",
            "2,2,1,5,Pedro Santos", })
    @DisplayName("Given page {0} and per page {1}, when calls find all, should return paged")
    void testGivenAValidPagingWhenCallsFindAllShouldReturnPaged(
            final int expectedPage,
            final int expectedPerPage,
            final int expectedItemsCount,
            final long expectedTotal,
            final String expectedMembers) {
        mockMembers();
        final var expectedTerms = "";
        final var expectedSort = PaginationFixture.SORT_NAME;
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        final var actualPage = memberGateway.findAll(aQuery);

        Assertions.assertEquals(expectedPage, actualPage.currentPage());
        Assertions.assertEquals(expectedPerPage, actualPage.perPage());
        Assertions.assertEquals(expectedTotal, actualPage.total());
        Assertions.assertEquals(expectedItemsCount, actualPage.items().size());

        int index = 0;
        for (final var expectedName : expectedMembers.split(";")) {
            Assertions.assertEquals(expectedName, actualPage.items().get(index).getName());
            index++;
        }
    }

    private void mockMembers() {
        final var coral = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));
        final var louvor = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_LOUVOR, true));

        memberRepository.saveAllAndFlush(List.of(
                MemberJpaEntity.from(newMemberWithDepartments(
                        MemberFixture.NAME, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true, MemberType.COMPONENT,
                        List.of(coral.getId()))),
                MemberJpaEntity.from(newMemberWithDepartments(
                        "Jane Smith", MemberFixture.ALT_PHONE, LocalDate.of(1985, 5, 15), true, MemberType.COMPONENT,
                        List.of(louvor.getId()))),
                MemberJpaEntity.from(newMemberWithDepartments(
                        "Pedro Santos", "11777777777", LocalDate.of(1995, 12, 20), true, MemberType.COMPONENT,
                        List.of())),
                MemberJpaEntity.from(newMemberWithDepartments(
                        "Maria Silva", "11666666666", LocalDate.of(1988, 3, 10), true, MemberType.COMPONENT,
                        List.of())),
                MemberJpaEntity.from(newMemberWithDepartments(
                        "Carlos Oliveira", "11555555555", LocalDate.of(1992, 7, 25), true, MemberType.COMPONENT,
                        List.of(coral.getId(), louvor.getId())))));
    }

    private Member newMemberWithDepartments(
            final String name,
            final String phone,
            final LocalDate birthDate,
            final boolean active,
            final MemberType type,
            final List<WorshipDepartmentID> worshipDepartments) {
        final var member = Member.newMember(name, phone, birthDate, active, type);
        member.addWorshipDepartments(worshipDepartments);
        return member;
    }

    private void assertMember(
            final Member actualMember,
            final MemberID expectedId,
            final String expectedName,
            final String expectedPhone,
            final LocalDate expectedBirthDate,
            final boolean expectedIsActive,
            final MemberType expectedMemberType,
            final List<WorshipDepartmentID> expectedWorshipDepartments,
            final java.time.Instant expectedCreatedAt,
            final java.time.Instant expectedUpdatedAt,
            final java.time.Instant expectedDeletedAt) {
        Assertions.assertEquals(expectedId, actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertEquals(sorted(expectedWorshipDepartments), sorted(actualMember.getWorshipDepartments()));
        Assertions.assertEquals(expectedCreatedAt, actualMember.getCreatedAt());
        Assertions.assertEquals(expectedUpdatedAt, actualMember.getUpdatedAt());
        Assertions.assertEquals(expectedDeletedAt, actualMember.getDeletedAt());
    }

    private List<WorshipDepartmentID> sorted(final List<WorshipDepartmentID> worshipDepartmentIds) {
        return worshipDepartmentIds.stream()
                .sorted(Comparator.comparing(WorshipDepartmentID::getValue))
                .toList();
    }
}
