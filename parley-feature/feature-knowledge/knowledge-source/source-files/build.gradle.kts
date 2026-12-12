plugins {
    id("module-java")
}

description = "Parley's files source: a folder of the host's, such as private notes, copied into a sandbox."

toolkitPublish {
    artifactId = "parley-knowledge-source-files"
}

dependencies {
    api(projects.parleyFeature.featureKnowledge.knowledgeApi)
}
