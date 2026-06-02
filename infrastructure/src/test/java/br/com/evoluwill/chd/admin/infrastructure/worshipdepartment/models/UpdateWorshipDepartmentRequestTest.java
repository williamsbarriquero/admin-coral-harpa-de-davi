package br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.json.JacksonTester;

import br.com.evoluwill.chd.admin.JacksonTest;

@JacksonTest
class UpdateWorshipDepartmentRequestTest {

    @Autowired
    private JacksonTester<UpdateWorshipDepartmentRequest> json;

    @Test
    void testUnmarshall() throws Exception {
        final var expectedName = "Coral";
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
