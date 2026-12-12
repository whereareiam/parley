import me.whereareiam.toolkit.versioning.extension.ToolkitVersioningExtension

plugins {
    base
    alias(libs.plugins.toolkit.shipshape)
    alias(libs.plugins.toolkit.versioning)
    alias(libs.plugins.toolkit.architecture)
}

// VERSION in CI; without it a development build of the next release, worked out from git.
val projectVersion = extensions.getByType<ToolkitVersioningExtension>().resolvedVersion().get()

allprojects {
    group = "me.whereareiam.parley"
    version = projectVersion
}

defaultTasks("build")

// Every module's Java and build files are held to the standard's general rules, a task per subject; `check` runs them.
shipshape {
    packageRoots.add("me.whereareiam.parley")
    javaRelease = 21
}
