plugins {
    id("module-api")
}

description = "Parley's triggers: what an agent heard in a chat, for a host to decide whether it answers."

dependencies {
    api(projects.parleyApi)
}
