plugins {
    id("module-java")
}

description = "Parley's sandboxes: folders filled from knowledge sources, and the tools agents read them with."

dependencies {
    api(projects.parleyFeature.featureKnowledge.knowledgeApi)

    implementation(libs.jackson.databind)
    implementation(libs.slf4j.api)

    testImplementation(projects.parleyTesting)
    testImplementation(libs.threeten.extra)
}
