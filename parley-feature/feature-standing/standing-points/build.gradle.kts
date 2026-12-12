plugins {
    id("module-java")
}

description = "Parley's standing by points: each reply nudges a member's points, and the points pick the agent's tone."

dependencies {
    api(projects.parleyFeature.featureStanding.standingApi)

    implementation(libs.jackson.databind)

    testImplementation(projects.parleyTesting)
}
