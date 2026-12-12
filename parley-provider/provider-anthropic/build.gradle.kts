plugins {
    id("module-java")
}

description = "Parley's provider for the Claude API."

dependencies {
    api(projects.parleyApi)

    implementation(libs.langchain4j.anthropic)
}
