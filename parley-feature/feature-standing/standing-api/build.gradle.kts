plugins {
    id("module-api")
}

description = "Parley's standing: how an agent regards each member, and where that is kept."

toolkitPublish {
    artifactId = "parley-standing-api"
}

dependencies {
    api(projects.parleyApi)
}
