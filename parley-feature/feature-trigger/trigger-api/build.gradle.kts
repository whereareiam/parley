plugins {
    id("module-api")
}

description = "Parley's triggers: what an agent heard in a chat, for a host to decide whether it answers."

toolkitPublish {
    artifactId = "parley-trigger-api"
}

dependencies {
    api(projects.parleyApi)
}
