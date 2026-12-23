plugins {
    id("module-java")
}

description = "Parley's standing by points: each message nudges its writer's points, and the points pick the agent's tone."

toolkitPublish {
    artifactId = "parley-standing-points"
}

dependencies {
    api(projects.parleyFeature.featureStanding.standingApi)

    implementation(libs.slf4j.api)

    testImplementation(projects.parleyTesting)
    testImplementation(libs.threeten.extra)
}
