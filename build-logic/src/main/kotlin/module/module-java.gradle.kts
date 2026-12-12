plugins {
    id("module-compilation")
    id("packaging-publication")
}

// A published module of Parley: hosts depend on it, so its sources and Javadoc are published beside it.
java {
    withSourcesJar()
    withJavadocJar()
}
