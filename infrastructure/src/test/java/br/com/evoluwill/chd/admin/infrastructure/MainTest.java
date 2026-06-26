package br.com.evoluwill.chd.admin.infrastructure;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.AbstractEnvironment;

class MainTest {

    @Test
    @DisplayName("should run main without error")
    void testMain() {
        String property = System.setProperty(AbstractEnvironment.ACTIVE_PROFILES_PROPERTY_NAME, "test-integration");
        Assertions.assertNull(property);
        Main.main(new String[]{});
    }
}
