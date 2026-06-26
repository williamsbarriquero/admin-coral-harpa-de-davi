package br.com.evoluwill.chd.admin.e2e.member;

import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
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
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.e2e.MockDsl;
import br.com.evoluwill.chd.admin.infrastructure.fixture.ApiPathsFixture;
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
        @DisplayName("As a catalog admin I should be able to create a new member with valid values")
        void testAsACatalogAdminIShouldBeAbleToCreateANewMemberWithValidValues() throws Exception {
                Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
                Assertions.assertEquals(0, memberRepository.count());

                final var expectedName = MemberFixture.NAME;
                final var expectedPhone = MemberFixture.PHONE;
                final var expectedBirthDate = MemberFixture.BIRTH_DATE;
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
        @DisplayName("As a catalog admin I should be able to create a new member with worship departments")
        void testAsACatalogAdminIShouldBeAbleToCreateANewMemberWithWorshipDepartments() throws Exception {
                Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
                Assertions.assertEquals(0, memberRepository.count());

                final var coral = givenAWorshipDepartment(WorshipDepartmentFixture.NAME, true);
                final var jovens = givenAWorshipDepartment("Jovens", true);

                final var expectedName = MemberFixture.NAME;
                final var expectedPhone = MemberFixture.PHONE;
                final var expectedBirthDate = MemberFixture.BIRTH_DATE;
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
        @DisplayName("As a catalog admin I should be able to navigate thru all members")
        void testAsACatalogAdminIShouldBeAbleToNavigateThruAllMembers() throws Exception {
                Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
                Assertions.assertEquals(0, memberRepository.count());

                givenAMember(MemberFixture.NAME, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true,
                                MemberType.COMPONENT,
                                List.of());
                givenAMember(MemberFixture.ALT_NAME, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true,
                                MemberType.COMPONENT,
                                List.of());
                givenAMember("Jim Doe", MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true, MemberType.COMPONENT,
                                List.of());

                listMembers(0, 1)
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.current_page", equalTo(0)))
                                .andExpect(jsonPath("$.per_page", equalTo(1)))
                                .andExpect(jsonPath("$.total", equalTo(3)))
                                .andExpect(jsonPath("$.items", hasSize(1)))
                                .andExpect(jsonPath("$.items[0].name", equalTo(MemberFixture.ALT_NAME)));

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
                                .andExpect(jsonPath("$.items[0].name", equalTo(MemberFixture.NAME)));

                listMembers(3, 1)
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.current_page", equalTo(3)))
                                .andExpect(jsonPath("$.per_page", equalTo(1)))
                                .andExpect(jsonPath("$.total", equalTo(3)))
                                .andExpect(jsonPath("$.items", hasSize(0)));
        }

        @Test
        @DisplayName("As a catalog admin I should be able to search between all members")
        void testAsACatalogAdminIShouldBeAbleToSearchBetweenAllMembers() throws Exception {
                Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
                Assertions.assertEquals(0, memberRepository.count());

                givenAMember(MemberFixture.NAME, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true,
                                MemberType.COMPONENT,
                                List.of());
                givenAMember(MemberFixture.ALT_NAME, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true,
                                MemberType.COMPONENT,
                                List.of());
                givenAMember("Jim Doe", MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true, MemberType.COMPONENT,
                                List.of());

                listMembers(0, 1)
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.current_page", equalTo(0)))
                                .andExpect(jsonPath("$.per_page", equalTo(1)))
                                .andExpect(jsonPath("$.total", equalTo(3)))
                                .andExpect(jsonPath("$.items", hasSize(1)))
                                .andExpect(jsonPath("$.items[0].name", equalTo(MemberFixture.ALT_NAME)));
        }

        @Test
        @DisplayName("As a catalog admin I should be able to sort all members by name desc")
        void testAsACatalogAdminIShouldBeAbleToSortAllMembersByNameDesc() throws Exception {
                Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
                Assertions.assertEquals(0, memberRepository.count());

                givenAMember(MemberFixture.NAME, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true,
                                MemberType.COMPONENT,
                                List.of());
                givenAMember(MemberFixture.ALT_NAME, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true,
                                MemberType.COMPONENT,
                                List.of());
                givenAMember("Jim Doe", MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true, MemberType.COMPONENT,
                                List.of());

                listMembers(0, 3)
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.current_page", equalTo(0)))
                                .andExpect(jsonPath("$.per_page", equalTo(3)))
                                .andExpect(jsonPath("$.total", equalTo(3)))
                                .andExpect(jsonPath("$.items", hasSize(3)))
                                .andExpect(jsonPath("$.items[0].name", equalTo(MemberFixture.ALT_NAME)))
                                .andExpect(jsonPath("$.items[1].name", equalTo("Jim Doe")))
                                .andExpect(jsonPath("$.items[2].name", equalTo(MemberFixture.NAME)));
        }

        @Test
        @DisplayName("As a catalog admin I should be able to get a member by its identifier")
        void testAsACatalogAdminIShouldBeAbleToGetAMemberByItsIdentifier() throws Exception {
                Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
                Assertions.assertEquals(0, memberRepository.count());

                final var coral = givenAWorshipDepartment(WorshipDepartmentFixture.NAME, true);
                final var jovens = givenAWorshipDepartment("Jovens", true);

                final var expectedName = MemberFixture.NAME;
                final var expectedPhone = MemberFixture.PHONE;
                final var expectedBirthDate = MemberFixture.BIRTH_DATE;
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
        @DisplayName("As a catalog admin I should be able to see a treated error by getting a not found member")
        void testAsACatalogAdminIShouldBeAbleToSeeATreatedErrorByGettingANotFoundMember() throws Exception {
                Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
                Assertions.assertEquals(0, memberRepository.count());

                final var aRequest = get(ApiPathsFixture.memberLocation(TestIdsFixture.FIXED_ID))
                                // .with(ApiTest.MEMBERS_JWT)
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON);

                this.mvc.perform(aRequest)
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message", equalTo(TestMessagesFixture.memberNotFoundMessage())));
        }

        @Test
        @DisplayName("As a catalog admin I should be able to update a member by its identifier")
        void testAsACatalogAdminIShouldBeAbleToUpdateAMemberByItsIdentifier() throws Exception {
                Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
                Assertions.assertEquals(0, memberRepository.count());

                final var coral = givenAWorshipDepartment(WorshipDepartmentFixture.NAME, true);
                final var jovens = givenAWorshipDepartment("Jovens", true);

                final var expectedName = MemberFixture.NAME;
                final var expectedPhone = MemberFixture.PHONE;
                final var expectedBirthDate = MemberFixture.BIRTH_DATE;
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
        @DisplayName("As a catalog admin I should be able to inactivate a member by its identifier")
        void testAsACatalogAdminIShouldBeAbleToInactivateAMemberByItsIdentifier() throws Exception {
                Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
                Assertions.assertEquals(0, memberRepository.count());

                final var coral = givenAWorshipDepartment(WorshipDepartmentFixture.NAME, true);
                final var jovens = givenAWorshipDepartment("Jovens", true);

                final var expectedName = MemberFixture.NAME;
                final var expectedPhone = MemberFixture.PHONE;
                final var expectedBirthDate = MemberFixture.BIRTH_DATE;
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
        @DisplayName("As a catalog admin I should be able to activate a member by its identifier")
        void testAsACatalogAdminIShouldBeAbleToActivateAMemberByItsIdentifier() throws Exception {
                Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
                Assertions.assertEquals(0, memberRepository.count());

                final var coral = givenAWorshipDepartment(WorshipDepartmentFixture.NAME, true);
                final var jovens = givenAWorshipDepartment("Jovens", true);

                final var expectedName = MemberFixture.NAME;
                final var expectedPhone = MemberFixture.PHONE;
                final var expectedBirthDate = MemberFixture.BIRTH_DATE;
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
        @DisplayName("As a catalog admin I should be able to delete a member by its identifier")
        void testAsACatalogAdminIShouldBeAbleToDeleteAMemberByItsIdentifier() throws Exception {
                Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
                Assertions.assertEquals(0, memberRepository.count());

                final var coral = givenAWorshipDepartment(WorshipDepartmentFixture.NAME, true);
                final var jovens = givenAWorshipDepartment("Jovens", true);

                final var actualId = givenAMember(
                                MemberFixture.NAME,
                                MemberFixture.PHONE,
                                MemberFixture.BIRTH_DATE,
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
        @DisplayName("As a catalog admin I should not see an error by deleting a not existent member")
        void testAsACatalogAdminIShouldNotSeeAnErrorByDeletingANotExistentMember() throws Exception {
                Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
                Assertions.assertEquals(0, memberRepository.count());

                deleteAMember(MemberID.from("12313"))
                                .andExpect(status().isNoContent());

                Assertions.assertEquals(0, memberRepository.count());
        }
}
