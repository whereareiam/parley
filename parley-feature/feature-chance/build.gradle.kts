plugins {
    id("module-java")
}

description = "Parley's chance: the tools roll, for dice, and pick, one of a list, for games in chat."

toolkitPublish {
    artifactId = "parley-chance"
}

dependencies {
    api(projects.parleyApi)

    testImplementation(projects.parleyTesting)
}
