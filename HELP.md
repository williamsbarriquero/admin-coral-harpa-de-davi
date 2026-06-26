# Read Me First

The following was discovered as part of building this project:

* O `compose.yaml` inclui PostgreSQL para desenvolvimento e testes E2E locais.

## Getting Started

### Reference Documentation

For further reference, please consider the following sections:

* [Official Gradle documentation](https://docs.gradle.org)
* [Spring Boot Gradle Plugin Reference Guide](https://docs.spring.io/spring-boot/4.0.6/gradle-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/4.0.6/gradle-plugin/packaging.html#packaging.boot.build-image)
* [GraalVM Native Image Support](https://docs.spring.io/spring-boot/4.0.6/reference/packaging/native-image/introducing-graalvm-native-images.html)
* [Spring Boot DevTools](https://docs.spring.io/spring-boot/4.0.6/reference/using/devtools.html)
* [Spring Configuration Processor](https://docs.spring.io/spring-boot/4.0.6/specification/configuration-metadata/annotation-processor.html)
* [Docker Compose Support](https://docs.spring.io/spring-boot/4.0.6/reference/features/dev-services.html#features.dev-services.docker-compose)
* [Spring Web](https://docs.spring.io/spring-boot/4.0.6/reference/web/servlet.html)

### Guides

The following guides illustrate how to use some features concretely:

* [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
* [Serving Web Content with Spring MVC](https://spring.io/guides/gs/serving-web-content/)
* [Building REST services with Spring](https://spring.io/guides/tutorials/rest/)

### Additional Links

These additional references should also help you:

* [Configure AOT settings in Build Plugin](https://docs.spring.io/spring-boot/4.0.6/how-to/aot.html)

### Docker Compose support

This project contains a Docker Compose file named `compose.yaml`.

### Testes E2E

Os testes com tag `e2eTest` **não rodam** em `./gradlew test` (são excluídos de propósito). Use a task dedicada:

```shell
# Opção 1: Docker Desktop em execução
./gradlew e2eTests

# Opção 2: PostgreSQL do compose (sem Testcontainers)
docker compose up -d
E2E_POSTGRES_PORT=5432 ./gradlew e2eTests
```

Credenciais esperadas: usuário `postgres`, senha `123456`, database `adm_chd` (ver `application-test-e2e.yml`).

## GraalVM Native Support

This project has been configured to let you generate either a lightweight container or a native executable.
It is also possible to run your tests in a native image.

### Lightweight Container with Cloud Native Buildpacks

If you're already familiar with Spring Boot container images support, this is the easiest way to get started.
Docker should be installed and configured on your machine prior to creating the image.

To create the image, run the following goal:

```shell
./gradlew bootBuildImage
```

Then, you can run the app like any other container:

```shell
docker run --rm -p 8080:8080 admin:0.0.1-SNAPSHOT
```

### Executable with Native Build Tools

Use this option if you want to explore more options such as running your tests in a native image.
The GraalVM `native-image` compiler should be installed and configured on your machine.

NOTE: GraalVM 25+ is required.

To create the executable, run the following goal:

```shell
./gradlew nativeCompile
```

Then, you can run the app as follows:

```shell
build/native/nativeCompile/admin
```

You can also run your existing tests suite in a native image.
This is an efficient way to validate the compatibility of your application.

To run your existing tests in a native image, run the following goal:

```shell
./gradlew nativeTest
```
