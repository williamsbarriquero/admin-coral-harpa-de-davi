package br.com.evoluwill.chd.admin.e2e.member;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.evoluwill.chd.admin.E2EPostgreSQLExtension;
import br.com.evoluwill.chd.admin.E2ETest;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.e2e.MockDsl;
import br.com.evoluwill.chd.admin.infrastructure.member.models.UpdateMemberRequest;
import br.com.evoluwill.chd.admin.infrastructure.member.persistence.MemberRepository;

@E2ETest
class MemberE2ETest implements MockDsl {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private MemberRepository memberRepository;

    @DynamicPropertySource
    static void setDatasourceProperties(final DynamicPropertyRegistry registry) {
        registry.add("postgres.port", E2EPostgreSQLExtension::mappedPort);
    }

    @Override
    public MockMvc mvc() {
        return this.mvc;
    }

    @Test
    public void asACatalogAdminIShouldBeAbleToCreateANewMemberWithValidValues() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, memberRepository.count());

        final var expectedName = "John Doe";
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.<WorshipDepartmentID>of();

        final var actualId = givenAMember(expectedName, expectedPhone, expectedBirthDate, expectedIsActive,
                expectedMemberType, expectedWorshipDepartments);

        final var actualMember = memberRepository.findById(actualId.getValue()).get();

        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertTrue(
                expectedWorshipDepartments.size() == actualMember.getWorshipDepartments().size()
                        && expectedWorshipDepartments
                                .containsAll(actualMember.getWorshipDepartments()));
        Assertions.assertNotNull(actualMember.getCreatedAt());
        Assertions.assertNotNull(actualMember.getUpdatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    void asACatalogAdminIShouldBeAbleToCreateANewMemberWithWorshipDepartments() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, memberRepository.count());

        final var coral = givenAWorshipDepartment("Coral", true);
        final var jovens = givenAWorshipDepartment("Jovens", true);

        final var expectedName = "John Doe";
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.of(coral, jovens);

        final var actualId = givenAMember(expectedName, expectedPhone, expectedBirthDate, expectedIsActive,
                expectedMemberType, expectedWorshipDepartments);

        final var actualMember = memberRepository.findById(actualId.getValue()).get();

        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertTrue(
                expectedWorshipDepartments.size() == actualMember.getWorshipDepartmentIDs().size()
                        && expectedWorshipDepartments
                                .containsAll(actualMember.getWorshipDepartmentIDs()));
        Assertions.assertNotNull(actualMember.getCreatedAt());
        Assertions.assertNotNull(actualMember.getUpdatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    void asACatalogAdminIShouldBeAbleToNavigateThruAllMembers() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, memberRepository.count());

        givenAMember("John Doe", "11999999999", LocalDate.of(1990, 1, 1), true, MemberType.COMPONENT,
                List.of());
        givenAMember("Jane Doe", "11999999999", LocalDate.of(1990, 1, 1), true, MemberType.COMPONENT,
                List.of());
        givenAMember("Jim Doe", "11999999999", LocalDate.of(1990, 1, 1), true, MemberType.COMPONENT, List.of());

        listMembers(0, 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current_page", equalTo(0)))
                .andExpect(jsonPath("$.per_page", equalTo(1)))
                .andExpect(jsonPath("$.total", equalTo(3)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].name", equalTo("Jane Doe")));

        listMembers(1, 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current_page", equalTo(1)))
                .andExpect(jsonPath("$.per_page", equalTo(1)))
                .andExpect(jsonPath("$.total", equalTo(3)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].name", equalTo("Jim Doe")));

        listMembers(2, 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current_page", equalTo(2)))
                .andExpect(jsonPath("$.per_page", equalTo(1)))
                .andExpect(jsonPath("$.total", equalTo(3)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].name", equalTo("John Doe")));

        listMembers(3, 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current_page", equalTo(3)))
                .andExpect(jsonPath("$.per_page", equalTo(1)))
                .andExpect(jsonPath("$.total", equalTo(3)))
                .andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void asACatalogAdminIShouldBeAbleToSearchBetweenAllMembers() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, memberRepository.count());

        givenAMember("John Doe", "11999999999", LocalDate.of(1990, 1, 1), true, MemberType.COMPONENT,
                List.of());
        givenAMember("Jane Doe", "11999999999", LocalDate.of(1990, 1, 1), true, MemberType.COMPONENT,
                List.of());
        givenAMember("Jim Doe", "11999999999", LocalDate.of(1990, 1, 1), true, MemberType.COMPONENT, List.of());

        listMembers(0, 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current_page", equalTo(0)))
                .andExpect(jsonPath("$.per_page", equalTo(1)))
                .andExpect(jsonPath("$.total", equalTo(3)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].name", equalTo("Jane Doe")));
    }

    @Test
    void asACatalogAdminIShouldBeAbleToSortAllMembersByNameDesc() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, memberRepository.count());

        givenAMember("John Doe", "11999999999", LocalDate.of(1990, 1, 1), true, MemberType.COMPONENT,
                List.of());
        givenAMember("Jane Doe", "11999999999", LocalDate.of(1990, 1, 1), true, MemberType.COMPONENT,
                List.of());
        givenAMember("Jim Doe", "11999999999", LocalDate.of(1990, 1, 1), true, MemberType.COMPONENT, List.of());

        listMembers(0, 3)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current_page", equalTo(0)))
                .andExpect(jsonPath("$.per_page", equalTo(3)))
                .andExpect(jsonPath("$.total", equalTo(3)))
                .andExpect(jsonPath("$.items", hasSize(3)))
                .andExpect(jsonPath("$.items[0].name", equalTo("Jane Doe")))
                .andExpect(jsonPath("$.items[1].name", equalTo("Jim Doe")))
                .andExpect(jsonPath("$.items[2].name", equalTo("John Doe")));
    }

    @Test
    void asACatalogAdminIShouldBeAbleToGetAMemberByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, memberRepository.count());

        final var coral = givenAWorshipDepartment("Coral", true);
        final var jovens = givenAWorshipDepartment("Jovens", true);

        final var expectedName = "John Doe";
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final Boolean expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.of(coral, jovens);
        final var expectedWorshipDepartmentIds = expectedWorshipDepartments.stream()
                .map(WorshipDepartmentID::getValue)
                .toList();

        final var actualId = givenAMember(expectedName, expectedPhone, expectedBirthDate, expectedIsActive,
                expectedMemberType, expectedWorshipDepartments);

        final var actualMember = retrieveAMember(actualId);

        Assertions.assertEquals(expectedName, actualMember.name());
        Assertions.assertEquals(expectedPhone, actualMember.phone());
        Assertions.assertEquals(expectedBirthDate, actualMember.birthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.active());
        Assertions.assertEquals(expectedMemberType, actualMember.type());
        Assertions.assertTrue(
                expectedWorshipDepartmentIds.size() == actualMember.worshipDepartments().size()
                        && expectedWorshipDepartmentIds
                                .containsAll(actualMember.worshipDepartments()));
        Assertions.assertNotNull(actualMember.createdAt());
        Assertions.assertNotNull(actualMember.updatedAt());
        Assertions.assertNull(actualMember.deletedAt());
    }

    @Test
    void asACatalogAdminIShouldBeAbleToSeeATreatedErrorByGettingANotFoundMember() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, memberRepository.count());

        final var aRequest = get("/members/123")
                // .with(ApiTest.MEMBERS_JWT)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        this.mvc.perform(aRequest)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", equalTo("Member with ID 123 was not found")));
    }

    @Test
    void asACatalogAdminIShouldBeAbleToUpdateAMemberByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, memberRepository.count());

        final var coral = givenAWorshipDepartment("Coral", true);
        final var jovens = givenAWorshipDepartment("Jovens", true);

        final var expectedName = "John Doe";
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.of(coral, jovens);

        final var actualId = givenAMember(expectedName, expectedPhone, expectedBirthDate, expectedIsActive,
                expectedMemberType, expectedWorshipDepartments);

        final var aRequestBody = new UpdateMemberRequest(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                mapTo(expectedWorshipDepartments, WorshipDepartmentID::getValue));

        updateAMember(actualId, aRequestBody)
                .andExpect(status().isOk());

        final var actualMember = memberRepository.findById(actualId.getValue()).get();

        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertTrue(
                expectedWorshipDepartments.size() == actualMember.getWorshipDepartmentIDs().size()
                        && expectedWorshipDepartments
                                .containsAll(actualMember.getWorshipDepartmentIDs()));
        Assertions.assertNotNull(actualMember.getCreatedAt());
        Assertions.assertNotNull(actualMember.getUpdatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    void asACatalogAdminIShouldBeAbleToInactivateAMemberByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, memberRepository.count());

        final var coral = givenAWorshipDepartment("Coral", true);
        final var jovens = givenAWorshipDepartment("Jovens", true);

        final var expectedName = "John Doe";
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedIsActive = false;
        final var expectedWorshipDepartments = List.of(coral, jovens);

        final var actualId = givenAMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments);

        final var aRequestBody = new UpdateMemberRequest(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                mapTo(expectedWorshipDepartments, WorshipDepartmentID::getValue));

        updateAMember(actualId, aRequestBody)
                .andExpect(status().isOk());

        final var actualMember = memberRepository.findById(actualId.getValue()).get();

        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertTrue(
                expectedWorshipDepartments.size() == actualMember.getWorshipDepartmentIDs().size()
                        && expectedWorshipDepartments
                                .containsAll(actualMember.getWorshipDepartmentIDs()));
        Assertions.assertNotNull(actualMember.getCreatedAt());
        Assertions.assertNotNull(actualMember.getUpdatedAt());
        Assertions.assertNotNull(actualMember.getDeletedAt());
    }

    @Test
    void asACatalogAdminIShouldBeAbleToActivateAMemberByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, memberRepository.count());

        final var coral = givenAWorshipDepartment("Coral", true);
        final var jovens = givenAWorshipDepartment("Jovens", true);

        final var expectedName = "John Doe";
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedIsActive = true;
        final var expectedWorshipDepartments = List.of(coral, jovens);

        final var actualId = givenAMember(expectedName, expectedPhone, expectedBirthDate, expectedIsActive,
                expectedMemberType, expectedWorshipDepartments);

        final var aRequestBody = new UpdateMemberRequest(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                mapTo(expectedWorshipDepartments, WorshipDepartmentID::getValue));

        updateAMember(actualId, aRequestBody)
                .andExpect(status().isOk());

        final var actualMember = memberRepository.findById(actualId.getValue()).get();

        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertTrue(
                expectedWorshipDepartments.size() == actualMember.getWorshipDepartmentIDs().size()
                        && expectedWorshipDepartments
                                .containsAll(actualMember.getWorshipDepartmentIDs()));
        Assertions.assertNotNull(actualMember.getCreatedAt());
        Assertions.assertNotNull(actualMember.getUpdatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    void asACatalogAdminIShouldBeAbleToDeleteAMemberByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, memberRepository.count());

        final var coral = givenAWorshipDepartment("Coral", true);
        final var jovens = givenAWorshipDepartment("Jovens", true);

        final var actualId = givenAMember(
                "John Doe",
                "11999999999",
                LocalDate.of(1990, 1, 1),
                true,
                MemberType.COMPONENT,
                List.of(coral, jovens));

        deleteAMember(actualId)
                .andExpect(status().isNoContent());

        Assertions.assertEquals(0, memberRepository.count());
        Assertions.assertFalse(memberRepository.existsById(actualId.getValue()));
        Assertions.assertEquals(0, memberRepository.count());
    }

    @Test
    void asACatalogAdminIShouldNotSeeAnErrorByDeletingANotExistentMember() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, memberRepository.count());

        deleteAMember(MemberID.from("12313"))
                .andExpect(status().isNoContent());

        Assertions.assertEquals(0, memberRepository.count());
    }
}
