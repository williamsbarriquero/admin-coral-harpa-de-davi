package br.com.evoluwill.chd.admin.infrastructure.member.models;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.json.JacksonTester;

import br.com.evoluwill.chd.admin.JacksonTest;
import br.com.evoluwill.chd.admin.domain.member.MemberType;

@JacksonTest
class MemberListResponseTest {

    @Autowired
    private JacksonTester<MemberListResponse> json;

    @Test
    void testMarshall() throws Exception {
        final var expectedId = "123";
        final var expectedName = "John Doe";
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final var expectedMemberType = MemberType.LEADER;
        final var expectedWorshipDepartments = List.of("123", "456");
        final var expectedIsActive = false;
        final var expectedCreatedAt = Instant.now();
        final var expectedUpdatedAt = Instant.now();
        final var expectedDeletedAt = Instant.now();

        final var response = new MemberListResponse(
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
                .hasJsonPathValue("$.updated_at", expectedUpdatedAt.toString())
                .hasJsonPathValue("$.deleted_at", expectedDeletedAt.toString());
    }
}
