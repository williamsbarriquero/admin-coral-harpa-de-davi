package br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.json.JacksonTester;

import br.com.evoluwill.chd.admin.JacksonTest;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;

@JacksonTest
class CreateWorshipDepartmentRequestTest {

    @Autowired
    private JacksonTester<CreateWorshipDepartmentRequest> json;

    @Test
    @DisplayName("should marshall to JSON")
    void testMarshall() throws Exception {
        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = true;

        final var request = new CreateWorshipDepartmentRequest(expectedName, expectedIsActive);

        final var actualJson = this.json.write(request);

        Assertions.assertThat(actualJson)
                .hasJsonPathValue("$.name", expectedName)
                .hasJsonPathValue("$.active", expectedIsActive);
    }

    @Test
    @DisplayName("should unmarshall from JSON")
    void testUnmarshall() throws Exception {
        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = true;

        final var json = """
                {
                  "name": "%s",
                  "active": %s
                }
                """.formatted(expectedName, expectedIsActive);

        final var actualJson = this.json.parse(json);

        Assertions.assertThat(actualJson)
                .hasFieldOrPropertyWithValue("name", expectedName)
                .hasFieldOrPropertyWithValue("active", expectedIsActive);
    }
}
