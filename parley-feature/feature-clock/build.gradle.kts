plugins {
    id("module-java")
}

description = "Parley's clock: the tool now, so an agent knows the date and time."

toolkitPublish {
    artifactId = "parley-clock"
}

dependencies {
    api(projects.parleyApi)

    testImplementation(projects.parleyTesting)
}
