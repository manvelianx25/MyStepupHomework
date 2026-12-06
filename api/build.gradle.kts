plugins {
    `java-library`
}

group = "com.mystepup"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // API-клиент используется как в API-, так и в UI-тестах.
    api("io.rest-assured:rest-assured:5.5.6")

    testImplementation(platform("org.junit:junit-bom:5.10.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.assertj:assertj-core:3.27.7")
}

tasks.test {
    useJUnitPlatform()
    systemProperty("file.encoding", "UTF-8")
    testLogging {
        events("passed", "failed")
        showStandardStreams = true
    }
}
