plugins {
    java
    jacoco
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

val lombokVersion = "1.18.46"

dependencies {
    implementation("io.vavr:vavr:0.10.4")

    compileOnly("org.projectlombok:lombok:$lombokVersion")
    annotationProcessor("org.projectlombok:lombok:$lombokVersion")
    testCompileOnly("org.projectlombok:lombok:$lombokVersion")
    testAnnotationProcessor("org.projectlombok:lombok:$lombokVersion")

    testImplementation(platform("org.junit:junit-bom:5.11.1"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testImplementation("org.mockito:mockito-junit-jupiter:5.23.0")
}

jacoco {
    toolVersion = "0.8.14"
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}

tasks.register<Test>("unitTests") {
    group = "verification"
    description = "Runs tests tagged with 'unitTest'"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("unitTest")
    }
    shouldRunAfter(tasks.named("test"))
}

tasks.register<Test>("integrationTests") {
    group = "verification"
    description = "Runs tests tagged with 'integrationTest'"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("integrationTest")
    }
    shouldRunAfter(tasks.named("test"))
}

tasks.register<Test>("e2eTests") {
    group = "verification"
    description = "Runs tests tagged with 'e2eTest'"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("e2eTest")
    }
    shouldRunAfter(tasks.named("test"))
}
