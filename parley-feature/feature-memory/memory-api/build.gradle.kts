plugins {
    id("module-api")
}

description = "Parley's memory: short notes an agent keeps about each member, and where they are kept."

toolkitPublish {
    artifactId = "parley-memory-api"
}

dependencies {
    api(projects.parleyApi)
}
