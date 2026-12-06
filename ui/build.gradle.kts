plugins {
    java
}

group = "com.mystepup"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(project(":api"))

    testImplementation(platform("org.junit:junit-bom:5.10.2"))
    testImplementation("com.fasterxml.jackson.core:jackson-databind:2.21.7")
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.assertj:assertj-core:3.27.7")

    testImplementation("com.codeborne:selenide:7.19.1")
}

tasks.test {
    useJUnitPlatform()
    systemProperty("file.encoding", "UTF-8")
    testLogging {
        events("passed", "failed")
        showStandardStreams = true
    }
}
