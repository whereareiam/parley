plugins {
    id("module-java")
}

description = "Parley's standing by points: each reply nudges a member's points, and the points pick the agent's tone."

toolkitPublish {
    artifactId = "parley-standing-points"
}

dependencies {
    api(projects.parleyFeature.featureStanding.standingApi)

    testImplementation(projects.parleyTesting)
    testImplementation(libs.threeten.extra)
}
