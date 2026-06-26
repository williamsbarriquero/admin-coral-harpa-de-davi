plugins {
    id("java-conventions")
    `java-library`
    `java-test-fixtures`
}

group = "tech.willeei.admin.catalogo.application"

dependencies {
    implementation(project(":domain"))

    implementation("org.yaml:snakeyaml:2.3") {
        version {
            strictly("2.3")
        }
    }

    testImplementation(testFixtures(project(":domain")))
    testFixturesApi(testFixtures(project(":domain")))
}
