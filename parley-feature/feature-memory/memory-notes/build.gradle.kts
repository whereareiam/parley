plugins {
    id("module-java")
}

description = "Parley's notes: an agent remembers what it learns about a member with a tool, and reads it next time."

toolkitPublish {
    artifactId = "parley-memory-notes"
}

dependencies {
    api(projects.parleyFeature.featureMemory.memoryApi)

    testImplementation(projects.parleyTesting)
}
