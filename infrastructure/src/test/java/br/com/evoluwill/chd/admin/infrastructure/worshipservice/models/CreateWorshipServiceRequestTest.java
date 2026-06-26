package br.com.evoluwill.chd.admin.infrastructure.worshipservice.models;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.json.JacksonTester;

import br.com.evoluwill.chd.admin.JacksonTest;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;

@JacksonTest
class CreateWorshipServiceRequestTest {

    @Autowired
    private JacksonTester<CreateWorshipServiceRequest> json;

    @Test
    @DisplayName("should marshall to JSON")
    void testMarshall() throws Exception {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = true;

        final var request = new CreateWorshipServiceRequest(expectedDescription, expectedIsActive);

        final var actualJson = this.json.write(request);

        Assertions.assertThat(actualJson)
                .hasJsonPathValue("$.description", expectedDescription)
                .hasJsonPathValue("$.active", expectedIsActive);
    }

    @Test
    @DisplayName("should unmarshall from JSON")
    void testUnmarshall() throws Exception {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = true;

        final var json = """
                {
                  "description": "%s",
                  "active": %s
                }
                """.formatted(expectedDescription, expectedIsActive);

        final var actualJson = this.json.parse(json);

        Assertions.assertThat(actualJson)
                .hasFieldOrPropertyWithValue("description", expectedDescription)
                .hasFieldOrPropertyWithValue("active", expectedIsActive);
    }
}
