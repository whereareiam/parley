plugins {
    id("module-api")
}

description = "Parley's knowledge: sandboxes an agent reads, and the sources that fill them."

dependencies {
    api(projects.parleyApi)
}
