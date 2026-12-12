plugins {
    id("module-java")
}

description = "Parley's provider for OpenAI-compatible APIs, such as OpenAI's own or a reseller's."

toolkitPublish {
    artifactId = "parley-openai"
}

dependencies {
    api(projects.parleyApi)

    implementation(libs.langchain4j.openai)
}
