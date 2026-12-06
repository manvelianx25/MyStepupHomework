plugins {
    base
}

// Запуск всех тестов из обоих модулей.
tasks.register("test") {
    group = "verification"
    description = "Runs API and UI autotests"
    dependsOn(":api:test", ":ui:test")
}

// Отдельный запуск API- и UI-тестов.
tasks.register("apiTest") {
    group = "verification"
    description = "Runs API autotests only"
    dependsOn(":api:test")
}

tasks.register("uiTest") {
    group = "verification"
    description = "Runs UI autotests only"
    dependsOn(":ui:test")
}

tasks.named("build") {
    dependsOn(":api:build", ":ui:build")
}
