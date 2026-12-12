plugins {
    id("module-java")
}

description = "Parley's triggers as Conditia conditions: words, a pattern, a mention, a reply and a quiet chat."

toolkitPublish {
    artifactId = "parley-trigger-conditia"
}

dependencies {
    api(projects.parleyFeature.featureTrigger.triggerApi)

    compileOnly(libs.conditia.api)
    compileOnly(libs.jackson.annotations)

    testImplementation(libs.conditia.api)
    testImplementation(libs.conditia.common)
    testImplementation(libs.conditia.testing)
}
