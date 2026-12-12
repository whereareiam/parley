plugins {
    id("module-suite")
}

description = "Parley's live suite: agents answering through a real provider, run with liveTest."

dependencies {
    testImplementation(projects.parleyCommon)
    testImplementation(projects.parleyFeature.featureClock)
    testImplementation(projects.parleyFeature.featureKnowledge.knowledgeSandbox)
    testImplementation(projects.parleyFeature.featureKnowledge.knowledgeSource.sourceFiles)
    testImplementation(projects.parleyFeature.featureMemory.memoryNotes)
    testImplementation(projects.parleyFeature.featureStanding.standingPoints)
    testImplementation(projects.parleyProvider.providerAnthropic)
    testImplementation(projects.parleyTesting)
}
