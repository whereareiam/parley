import org.gradle.api.initialization.resolve.RepositoriesMode

rootProject.name = "parley"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")

    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://registry.whereareiam.me/maven/packages")
    }
}

plugins {
    // Downloads the Java toolchain the conventions ask for when the machine has none.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)

    repositories {
        mavenCentral()
        maven("https://registry.whereareiam.me/maven/packages")
    }
}

include(":parley-api")
include(":parley-bom")
include(":parley-common")

include(":parley-provider:provider-anthropic")
include(":parley-provider:provider-openai")
include(":parley-provider:provider-typesafe")

include(":parley-feature:feature-standing:standing-api")
include(":parley-feature:feature-standing:standing-points")

include(":parley-feature:feature-clock")
include(":parley-feature:feature-chance")

include(":parley-feature:feature-memory:memory-api")
include(":parley-feature:feature-memory:memory-notes")

include(":parley-feature:feature-profile:profile-api")
include(":parley-feature:feature-profile:profile-tool")

include(":parley-feature:feature-trigger:trigger-api")
include(":parley-feature:feature-trigger:trigger-conditia")

include(":parley-feature:feature-knowledge:knowledge-api")
include(":parley-feature:feature-knowledge:knowledge-sandbox")
include(":parley-feature:feature-knowledge:knowledge-source:source-git")
include(":parley-feature:feature-knowledge:knowledge-source:source-files")

include(":parley-testing")
include(":parley-live")
