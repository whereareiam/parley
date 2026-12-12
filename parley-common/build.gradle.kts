plugins {
    id("module-java")
}

description = "Parley's standard agents and chains, which the door at Parley's root builds; no host compiles against it."

toolkitPublish {
    artifactId = "parley-common"
}

dependencies {
    api(projects.parleyApi)

    implementation(libs.jackson.databind)
    implementation(libs.slf4j.api)

    testImplementation(projects.parleyTesting)
    testImplementation(libs.threeten.extra)
}
