import org.gradle.api.tasks.testing.Test

plugins {
    java
}

group = "com.mystepup"
version = "1.0-SNAPSHOT"


repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testImplementation("org.assertj:assertj-core:3.27.7")
    implementation("io.rest-assured:rest-assured:5.5.6")
    testImplementation("com.fasterxml.jackson.core:jackson-databind:2.21.7")

    // Selenide
    testImplementation("com.codeborne:selenide:7.19.1")
}

tasks.test {
    useJUnitPlatform()
}