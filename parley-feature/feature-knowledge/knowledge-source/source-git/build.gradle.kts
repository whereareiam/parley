plugins {
    id("module-java")
}

description = "Parley's git source: a repository at a branch or tag, cloned without history into a sandbox."

toolkitPublish {
    artifactId = "parley-knowledge-source-git"
}

dependencies {
    api(projects.parleyFeature.featureKnowledge.knowledgeApi)

    implementation(libs.jgit)
}
