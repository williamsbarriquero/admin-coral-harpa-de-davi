buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        classpath("org.flywaydb:flyway-database-postgresql:12.7.0")
    }
}

plugins {
    id("java-conventions")
    `java-test-fixtures`
    id("jacoco-report-aggregation")
    application
    id("org.springframework.boot") version "4.0.6"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.flywaydb.flyway") version "12.7.0"
}

group = "br.com.evoluwill.chd.admin.infrastructure"

tasks.withType<Test>().configureEach {
    maxParallelForks = 1
}

tasks.named<Test>("test") {
    useJUnitPlatform {
        excludeTags("e2eTest")
    }
}


tasks.bootJar {
    archiveFileName.set("application.jar")
    destinationDirectory.set(rootProject.layout.buildDirectory.dir("libs"))
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":application"))

    runtimeOnly("org.postgresql:postgresql:42.7.7")

    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.3")

    implementation("org.springframework.boot:spring-boot-starter-webmvc") {
        exclude(group = "org.springframework.boot", module = "spring-boot-starter-tomcat")
    }
    implementation("org.springframework.boot:spring-boot-starter-jetty")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-amqp")
    // implementation("org.springframework.boot:spring-boot-starter-security")
    // implementation("org.springframework.boot:spring-boot-starter-oauth2-client")
    // implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.springframework.boot:spring-boot-starter-jackson")
    implementation("tools.jackson.core:jackson-databind:3.1.2")

    testImplementation("org.flywaydb:flyway-core")
    testImplementation("org.flywaydb:flyway-database-postgresql")

    implementation("org.yaml:snakeyaml:2.6") {
        version {
            strictly("2.6")
        }
    }

    testImplementation("org.springframework.amqp:spring-rabbit-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    // testImplementation("org.springframework.boot:spring-boot-starter-security-test")
    testImplementation("org.springframework.boot:spring-boot-starter-amqp-test")
    testImplementation("org.springframework.boot:spring-boot-starter-jackson-test")

    testImplementation(testFixtures(project(":domain")))
    testImplementation(testFixtures(project(":application")))
    testFixturesApi(testFixtures(project(":domain")))
    testImplementation(platform("org.testcontainers:testcontainers-bom:2.0.5"))
    testImplementation("org.testcontainers:testcontainers")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")

    testRuntimeOnly("com.h2database:h2:2.4.240")
}

flyway {
    url = System.getenv("FLYWAY_DB") ?: "jdbc:postgresql://localhost:5432/adm_chd"
    user = System.getenv("FLYWAY_USER") ?: "postgres"
    password = System.getenv("FLYWAY_PASS") ?: "9655"
    cleanDisabled = false
}

tasks.named<JacocoReport>("testCodeCoverageReport") {
    reports {
        xml.required.set(true)
        xml.outputLocation.set(
            rootProject.layout.projectDirectory.file("build/reports/jacoco/test/jacocoTestReport.xml")
        )
        html.required.set(true)
        html.outputLocation.set(rootProject.layout.projectDirectory.dir("build/reports/jacoco/test"))
    }
}

tasks.named<JacocoReport>("jacocoTestReport") {
    dependsOn(tasks.named<JacocoReport>("testCodeCoverageReport"))
}
