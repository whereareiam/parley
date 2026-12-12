plugins {
    id("module-java")
}

description = "Parley's member_info tool: an agent asks the host's facts about a member when it needs them."

toolkitPublish {
    artifactId = "parley-profile-tool"
}

dependencies {
    api(projects.parleyFeature.featureProfile.profileApi)

    testImplementation(projects.parleyTesting)
}
