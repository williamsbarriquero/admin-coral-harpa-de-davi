package br.com.evoluwill.chd.admin;

import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ExtensionContext.Store.CloseableResource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Provides PostgreSQL for E2E tests via Testcontainers (Docker) or an external
 * instance.
 * <p>
 * External mode: set {@code E2E_POSTGRES_PORT} (or system property
 * {@code e2e.postgres.port})
 * to the host port of a running PostgreSQL with database {@code adm_chd}, user
 * {@code postgres},
 * password {@code 123456} (see {@code application-test-e2e.yml}).
 */
public final class E2EPostgreSQLExtension implements BeforeAllCallback {

    private static final Namespace NS = Namespace.create(E2EPostgreSQLExtension.class);
    private static final String STORE_KEY = "postgres-closeable";
    private static final AtomicInteger MAPPED_PORT = new AtomicInteger();

    @Override
    public void beforeAll(final ExtensionContext context) {
        context.getRoot().getStore(NS).getOrComputeIfAbsent(STORE_KEY, key -> startPostgres());
    }

    private static CloseableResource startPostgres() {
        final var externalPort = resolveExternalPort();
        if (externalPort.isPresent()) {
            MAPPED_PORT.set(externalPort.getAsInt());
            return () -> MAPPED_PORT.set(0);
        }

        if (DockerClientFactory.instance().isDockerAvailable()) {
            return new ManagedPostgres(newPostgresContainer());
        }

        throw new IllegalStateException("""
                E2E tests require Docker (Testcontainers) or an external PostgreSQL.

                Option 1 — Docker: start Docker Desktop, then run:
                  ./gradlew :infrastructure:e2eTests

                Option 2 — External PostgreSQL (e.g. docker compose):
                  docker compose up -d
                  E2E_POSTGRES_PORT=5432 ./gradlew :infrastructure:e2eTests
                """);
    }

    private static OptionalInt resolveExternalPort() {
        final var fromEnv = System.getenv("E2E_POSTGRES_PORT");
        if (fromEnv != null && !fromEnv.isBlank()) {
            return OptionalInt.of(Integer.parseInt(fromEnv.trim()));
        }
        final var fromProperty = System.getProperty("e2e.postgres.port");
        if (fromProperty != null && !fromProperty.isBlank()) {
            return OptionalInt.of(Integer.parseInt(fromProperty.trim()));
        }
        return OptionalInt.empty();
    }

    private static final class ManagedPostgres implements CloseableResource {

        private final PostgreSQLContainer<?> container;

        ManagedPostgres(final PostgreSQLContainer<?> container) {
            this.container = container;
            this.container.start();
            MAPPED_PORT.set(this.container.getMappedPort(5432));
        }

        @Override
        public void close() {
            this.container.stop();
            MAPPED_PORT.set(0);
        }
    }

    @SuppressWarnings("resource")
    private static PostgreSQLContainer<?> newPostgresContainer() {
        return new PostgreSQLContainer<>("postgres:16")
                .withPassword("123456")
                .withUsername("postgres")
                .withDatabaseName("adm_chd");
    }

    public static int mappedPort() {
        final int port = MAPPED_PORT.get();
        if (port <= 0) {
            throw new IllegalStateException("E2E PostgreSQL is not running");
        }
        return port;
    }

    public static boolean isRunning() {
        return MAPPED_PORT.get() > 0;
    }
}
