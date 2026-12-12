plugins {
    id("module-compilation")
}

// A suite of tests across Parley's modules that calls real providers, so it spends tokens: `test` leaves it out, and
// `liveTest` runs it with the key file PARLEY_LIVE_KEY_FILE names. Nothing of it is published.
tasks.named<Test>("test") {
    useJUnitPlatform {
        excludeTags("live")
    }
}

val liveTest = tasks.register<Test>("liveTest") {
    description = "Runs the live suite against a real provider; needs PARLEY_LIVE_KEY_FILE."
    group = "verification"
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    useJUnitPlatform {
        includeTags("live")
    }
    outputs.upToDateWhen { false }
}
