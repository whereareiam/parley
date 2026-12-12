plugins {
    id("module-java")
}

description = "Parley's test helpers: scripted models and providers, and a transcript kept in memory."

toolkitPublish {
    artifactId = "parley-testing"
}

dependencies {
    api(projects.parleyApi)
}
