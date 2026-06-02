plugins {
    id("java-conventions")
    `java-library`
}

group = "tech.willeei.admin.catalogo.domain"

dependencies {
    testImplementation("com.github.javafaker:javafaker:1.0.2") {
        exclude(module = "snakeyaml")
    }
}

val testClasses by configurations.creating {
    extendsFrom(configurations.testImplementation.get())
}

tasks.register<Jar>("testJar") {
    archiveClassifier.set("test")
    from(sourceSets.test.get().output)
}

artifacts {
    add(testClasses.name, tasks.named<Jar>("testJar"))
}
