plugins {
    id("module-api")
}

description = "Parley's knowledge: sandboxes an agent reads, and the sources that fill them."

toolkitPublish {
    artifactId = "parley-knowledge-api"
}

dependencies {
    api(projects.parleyApi)
}
