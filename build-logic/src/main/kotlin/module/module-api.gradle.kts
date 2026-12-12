import me.whereareiam.toolkit.architecture.model.ArchitectureExtension

plugins {
    id("module-java")
}

// Public contracts that hosts, features and providers compile against.
extensions.configure<ArchitectureExtension> {
    kind = api
}
