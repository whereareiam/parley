import me.whereareiam.toolkit.architecture.model.ArchitectureExtension
import me.whereareiam.toolkit.versioning.extension.ToolkitVersioningExtension

plugins {
    alias(libs.plugins.toolkit.shipshape)
    alias(libs.plugins.toolkit.versioning)
    alias(libs.plugins.toolkit.architecture)
    id("module-java")
}

// VERSION in CI; without it a development build of the next release, worked out from git.
val projectVersion = extensions.getByType<ToolkitVersioningExtension>().resolvedVersion().get()

allprojects {
    group = "me.whereareiam.parley"
    version = projectVersion
}

defaultTasks("build")

// Parley's root is the one module a host names: it holds Parley, the door that builds agents, over the standard
// implementation in parley-common, which no host compiles against.
description = "Parley: the door a host builds its agents with."

toolkitPublish {
    artifactId = "parley"
}

extensions.configure<ArchitectureExtension> {
    kind = assembly
}

dependencies {
    api(projects.parleyApi)

    implementation(projects.parleyCommon)

    testImplementation(projects.parleyProvider.providerAnthropic)
    testImplementation(projects.parleyTesting)
}

// Every module's Java and build files are held to the standard's general rules, a task per subject; `check` runs them.
shipshape {
    packageRoots.add("me.whereareiam.parley")
    javaRelease = 21
}
