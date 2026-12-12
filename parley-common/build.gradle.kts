plugins {
    id("module-java")
}

description = "Parley's standard agents and chains: the door hosts build their agents with."

dependencies {
    api(projects.parleyApi)

    implementation(libs.jackson.databind)
    implementation(libs.slf4j.api)

    testImplementation(projects.parleyTesting)
    testImplementation(libs.threeten.extra)
}
