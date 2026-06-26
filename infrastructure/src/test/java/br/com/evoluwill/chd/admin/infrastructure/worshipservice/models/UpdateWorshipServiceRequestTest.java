package br.com.evoluwill.chd.admin.infrastructure.worshipservice.models;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.json.JacksonTester;

import br.com.evoluwill.chd.admin.JacksonTest;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;

@JacksonTest
class UpdateWorshipServiceRequestTest {

    @Autowired
    private JacksonTester<UpdateWorshipServiceRequest> json;

    @Test
    @DisplayName("should unmarshall from JSON")
    void testUnmarshall() throws Exception {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;

        final var json = """
                {
                  "description": "%s"
                }
                """.formatted(expectedDescription);

        final var actualJson = this.json.parse(json);

        Assertions.assertThat(actualJson)
                .hasFieldOrPropertyWithValue("description", expectedDescription);
    }
}
