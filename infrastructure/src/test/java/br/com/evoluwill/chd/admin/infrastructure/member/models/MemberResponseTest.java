package br.com.evoluwill.chd.admin.infrastructure.member.models;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.json.JacksonTester;

import br.com.evoluwill.chd.admin.JacksonTest;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;

@JacksonTest
class MemberResponseTest {

    @Autowired
    private JacksonTester<MemberResponse> json;

    @Test
    @DisplayName("should marshall to JSON")
    void testMarshall() throws Exception {
        final var expectedId = TestIdsFixture.FIXED_ID;
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedMemberType = MemberType.LEADER;
        final var expectedWorshipDepartments = TestIdsFixture.defaultWorshipDepartmentIdValues();
        final var expectedIsActive = false;
        final var expectedCreatedAt = Instant.now();
        final var expectedUpdatedAt = Instant.now();
        final var expectedDeletedAt = Instant.now();

        final var response = new MemberResponse(
                expectedId,
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments,
                expectedCreatedAt,
                expectedUpdatedAt,
                expectedDeletedAt);

        final var actualJson = this.json.write(response);

        Assertions.assertThat(actualJson)
                .hasJsonPathValue("$.id", expectedId)
                .hasJsonPathValue("$.name", expectedName)
                .hasJsonPathValue("$.phone", expectedPhone)
                .hasJsonPathValue("$.birth_date", expectedBirthDate.toString())
                .hasJsonPathValue("$.type", expectedMemberType.name())
                .hasJsonPathValue("$.worship_departments", expectedWorshipDepartments)
                .hasJsonPathValue("$.active", expectedIsActive)
                .hasJsonPathValue("$.created_at", expectedCreatedAt.toString())
                .hasJsonPathValue("$.deleted_at", expectedDeletedAt.toString())
                .hasJsonPathValue("$.updated_at", expectedUpdatedAt.toString());
    }

    @Test
    @DisplayName("should unmarshall from JSON")
    void testUnmarshall() throws Exception {
        final var expectedId = TestIdsFixture.FIXED_ID;
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedMemberType = MemberType.LEADER;
        final var expectedWorshipDepartments = TestIdsFixture.defaultWorshipDepartmentIdValues();
        final var expectedIsActive = false;
        final var expectedCreatedAt = Instant.now();
        final var expectedUpdatedAt = Instant.now();
        final var expectedDeletedAt = Instant.now();

        final var worshipDepartmentsJson = expectedWorshipDepartments.stream()
                .map(id -> "\"" + id + "\"")
                .reduce((left, right) -> left + ", " + right)
                .orElse("");

        final var json = """
                {
                  "id": "%s",
                  "name": "%s",
                  "phone": "%s",
                  "birth_date": "%s",
                  "type": "%s",
                  "worship_departments": [%s],
                  "active": %s,
                  "created_at": "%s",
                  "updated_at": "%s",
                  "deleted_at": "%s"
                }
                """.formatted(
                expectedId,
                expectedName,
                expectedPhone,
                expectedBirthDate.toString(),
                expectedMemberType.name(),
                worshipDepartmentsJson,
                expectedIsActive,
                expectedCreatedAt.toString(),
                expectedUpdatedAt.toString(),
                expectedDeletedAt.toString());

        final var actualJson = this.json.parse(json);

        Assertions.assertThat(actualJson)
                .hasFieldOrPropertyWithValue("id", expectedId)
                .hasFieldOrPropertyWithValue("name", expectedName)
                .hasFieldOrPropertyWithValue("phone", expectedPhone)
                .hasFieldOrPropertyWithValue("birthDate", expectedBirthDate)
                .hasFieldOrPropertyWithValue("type", expectedMemberType)
                .hasFieldOrPropertyWithValue("worshipDepartments", expectedWorshipDepartments)
                .hasFieldOrPropertyWithValue("active", expectedIsActive)
                .hasFieldOrPropertyWithValue("createdAt", expectedCreatedAt)
                .hasFieldOrPropertyWithValue("updatedAt", expectedUpdatedAt)
                .hasFieldOrPropertyWithValue("deletedAt", expectedDeletedAt);
    }
}
