package br.com.evoluwill.chd.admin.infrastructure.member.models;

import java.time.LocalDate;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.json.JacksonTester;

import br.com.evoluwill.chd.admin.JacksonTest;
import br.com.evoluwill.chd.admin.domain.member.MemberType;

@JacksonTest
class CreateMemberRequestTest {

    @Autowired
    private JacksonTester<CreateMemberRequest> json;

    @Test
    void testMarshall() throws Exception {
        final var expectedName = "John Doe";
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final var expectedMemberType = MemberType.LEADER;
        final var expectedWorshipDepartments = List.of("123", "456");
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
    void testUnmarshall() throws Exception {
        final var expectedName = "John Doe";
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final var expectedMemberType = MemberType.LEADER;
        final var expectedWorshipDepartments = List.of("123", "456");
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
