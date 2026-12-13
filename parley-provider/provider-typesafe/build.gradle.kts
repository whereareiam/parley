plugins {
    id("module-java")
}

description = "Parley's provider for TypeSafe's API, whose System One models such as Jev judge chats."

toolkitPublish {
    artifactId = "parley-typesafe"
}

dependencies {
    api(projects.parleyApi)

    implementation(libs.jackson.databind)
}
