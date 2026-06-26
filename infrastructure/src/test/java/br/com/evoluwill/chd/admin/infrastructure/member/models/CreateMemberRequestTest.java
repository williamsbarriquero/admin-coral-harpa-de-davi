package br.com.evoluwill.chd.admin.infrastructure.member.models;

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
class CreateMemberRequestTest {

    @Autowired
    private JacksonTester<CreateMemberRequest> json;

    @Test
    @DisplayName("should marshall to JSON")
    void testMarshall() throws Exception {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedMemberType = MemberType.LEADER;
        final var expectedWorshipDepartments = TestIdsFixture.defaultWorshipDepartmentIdValues();
        final var expectedIsActive = true;

        final var request = new CreateMemberRequest(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments);

        final var actualJson = this.json.write(request);

        Assertions.assertThat(actualJson)
                .hasJsonPathValue("$.name", expectedName)
                .hasJsonPathValue("$.phone", expectedPhone)
                .hasJsonPathValue("$.birth_date", expectedBirthDate)
                .hasJsonPathValue("$.type", expectedMemberType)
                .hasJsonPathValue("$.worship_departments", expectedWorshipDepartments)
                .hasJsonPathValue("$.active", expectedIsActive);

    }

    @Test
    @DisplayName("should unmarshall from JSON")
    void testUnmarshall() throws Exception {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedMemberType = MemberType.LEADER;
        final var expectedWorshipDepartments = TestIdsFixture.defaultWorshipDepartmentIdValues();
        final var expectedIsActive = true;

        final var worshipDepartmentsJson = expectedWorshipDepartments.stream()
                .map(id -> "\"" + id + "\"")
                .reduce((left, right) -> left + ", " + right)
                .orElse("");

        final var json = """
                {
                  "name": "%s",
                  "phone": "%s",
                  "birth_date": "%s",
                  "type": "%s",
                  "worship_departments": [%s],
                  "active": %s
                }
                """.formatted(
                expectedName,
                expectedPhone,
                expectedBirthDate.toString(),
                expectedMemberType.name(),
                worshipDepartmentsJson,
                expectedIsActive);

        final var actualJson = this.json.parse(json);

        Assertions.assertThat(actualJson)
                .hasFieldOrPropertyWithValue("name", expectedName)
                .hasFieldOrPropertyWithValue("phone", expectedPhone)
                .hasFieldOrPropertyWithValue("birthDate", expectedBirthDate)
                .hasFieldOrPropertyWithValue("type", expectedMemberType)
                .hasFieldOrPropertyWithValue("worshipDepartments", expectedWorshipDepartments)
                .hasFieldOrPropertyWithValue("active", expectedIsActive);
    }
}
