plugins {
    id("java-conventions")
    `java-library`
    `java-test-fixtures`
}

group = "tech.willeei.admin.catalogo.domain"

dependencies {
    testImplementation("com.github.javafaker:javafaker:1.0.2") {
        exclude(module = "snakeyaml")
    }
}
