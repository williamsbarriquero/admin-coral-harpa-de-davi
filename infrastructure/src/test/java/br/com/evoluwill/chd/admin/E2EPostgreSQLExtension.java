package br.com.evoluwill.chd.admin;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assumptions.assumeTrue;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ExtensionContext.Store.CloseableResource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Starts a shared PostgreSQL Testcontainer for E2E tests and registers shutdown
 * with JUnit's root {@link CloseableResource} store (same lifecycle pattern as
 * {@code @Container}).
 */
@Order(Integer.MIN_VALUE)
public final class E2EPostgreSQLExtension implements BeforeAllCallback {

    private static final Namespace NS = Namespace.create(E2EPostgreSQLExtension.class);
    private static final AtomicInteger MAPPED_PORT = new AtomicInteger();

    @Override
    public void beforeAll(final ExtensionContext context) {
        assumeTrue(DockerClientFactory.instance().isDockerAvailable(), "Docker not available");
        context.getRoot().getStore(NS).getOrComputeIfAbsent("postgres-closeable", key -> {
            final ManagedPostgres managed = new ManagedPostgres(newPostgresContainer());
            MAPPED_PORT.set(managed.mappedPort());
            return managed;
        });
    }

    private static final class ManagedPostgres implements CloseableResource {

        private final PostgreSQLContainer<?> container;

        ManagedPostgres(final PostgreSQLContainer<?> container) {
            this.container = container;
            this.container.start();
        }

        @Override
        public void close() {
            this.container.stop();
            MAPPED_PORT.set(0);
        }

        int mappedPort() {
            return this.container.getMappedPort(5432);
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
            throw new IllegalStateException("E2E PostgreSQL container is not running");
        }
        return port;
    }

    public static boolean isRunning() {
        return MAPPED_PORT.get() > 0;
    }
}
