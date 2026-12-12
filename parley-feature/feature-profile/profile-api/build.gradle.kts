plugins {
    id("module-api")
}

description = "Parley's profiles: facts the host keeps about members, such as their languages, for an agent to ask."

dependencies {
    api(projects.parleyApi)
}
