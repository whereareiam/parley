plugins {
    `java-platform`
    id("packaging-publication")
}

description = "Parley's bill of materials: the version of every published Parley module, imported once with platform()."

toolkitPublish {
    artifactId = "parley-bom"
    component = "javaPlatform"
}

// Every published module of Parley, so a host names the version once and leaves it off each Parley dependency.
val members = listOf(
    rootProject,
    projects.parleyApi,
    projects.parleyCommon,
    projects.parleyTesting,
    projects.parleyProvider.providerAnthropic,
    projects.parleyProvider.providerOpenai,
    projects.parleyProvider.providerTypesafe,
    projects.parleyFeature.featureClock,
    projects.parleyFeature.featureChance,
    projects.parleyFeature.featureStanding.standingApi,
    projects.parleyFeature.featureStanding.standingPoints,
    projects.parleyFeature.featureMemory.memoryApi,
    projects.parleyFeature.featureMemory.memoryNotes,
    projects.parleyFeature.featureProfile.profileApi,
    projects.parleyFeature.featureProfile.profileTool,
    projects.parleyFeature.featureTrigger.triggerApi,
    projects.parleyFeature.featureTrigger.triggerConditia,
    projects.parleyFeature.featureKnowledge.knowledgeApi,
    projects.parleyFeature.featureKnowledge.knowledgeSandbox,
    projects.parleyFeature.featureKnowledge.knowledgeSource.sourceGit,
    projects.parleyFeature.featureKnowledge.knowledgeSource.sourceFiles,
)

dependencies {
    constraints {
        members.forEach { api(it) }
    }
}

// A module that is published but left out here would make hosts name its version by hand again.
gradle.projectsEvaluated {
    val listed = members.map { if (it is Project) it.path else (it as ProjectDependency).path }.toSet()
    val missing = rootProject.allprojects
        .filter { it != project && it.plugins.hasPlugin("packaging-publication") && it.path !in listed }
        .map { it.path }
    if (missing.isNotEmpty())
        throw GradleException("Parley's BOM leaves out the published modules $missing; add them to parley-bom")
}
