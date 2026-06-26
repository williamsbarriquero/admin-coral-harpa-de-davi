plugins {
    id("org.sonarqube") version "7.3.0.8198"
}

sonar {
    properties {
        property("sonar.organization", "williamsbarriquero")
        property("sonar.projectKey", "williamsbarriquero_admin-coral-harpa-de-davi")
        property("sonar.host.url", "https://sonarcloud.io")

        property("sonar.java.source", "25")
        property("sonar.java.target", "25")
        property("sonar.sourceEncoding", "UTF-8")

        property(
            "sonar.coverage.jacoco.xmlReportPaths",
            layout.buildDirectory.file("reports/jacoco/test/jacocoTestReport.xml").get().asFile.path,
        )

        property("sonar.exclusions", "**/build/**,**/generated/**")
        property("sonar.cpd.exclusions", "**/db/migration/**")

        property("sonar.qualitygate.wait", "true")
    }
}

tasks.named("sonar") {
    dependsOn(":infrastructure:testCodeCoverageReport")
}

tasks.register("e2eTests") {
    group = "verification"
    description = "Executa testes E2E do módulo infrastructure"
    dependsOn(":infrastructure:e2eTests")
}
