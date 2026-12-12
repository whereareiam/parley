plugins {
    id("module-api")
}

description = "Parley's profiles: facts the host keeps about members, such as their languages, for an agent to ask."

toolkitPublish {
    artifactId = "parley-profile-api"
}

dependencies {
    api(projects.parleyApi)
}
