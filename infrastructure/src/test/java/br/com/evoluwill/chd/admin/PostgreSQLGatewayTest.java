package br.com.evoluwill.chd.admin;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.ActiveProfiles;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@ActiveProfiles("test-integration")
@ComponentScan(basePackages = "br.com.evoluwill.chd.admin.infrastructure", useDefaultFilters = false, includeFilters = {
    @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*PostgreSQLGateway")
})
@DataJpaTest
@ExtendWith(DatabaseCleanUpExtension.class)
@Tag("integrationTest")
public @interface PostgreSQLGatewayTest {
}
