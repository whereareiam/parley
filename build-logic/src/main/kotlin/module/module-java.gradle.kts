import me.whereareiam.parley.buildlogic.module.catalog
import me.whereareiam.parley.buildlogic.module.library
import me.whereareiam.parley.buildlogic.module.version
import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
    `java-library`
    id("io.freefair.lombok")
    id("me.whereareiam.toolkit.architecture")
    id("packaging-publication")
}

// Compilation, test and publication defaults of every Java module of Parley; each is published for hosts. Java 21, so hosts that downgrade it for older Java,
// such as Minecraft plugins, can use it.
val javaVersion = catalog.version("java").toInt()

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
    withSourcesJar()
    withJavadocJar()
}

// Constructors keep their parameters' names, so a host reads settings records through their constructor also where
// they were downgraded to an older Java and are plain classes.
tasks.withType<JavaCompile>().configureEach {
    options.release.set(javaVersion)
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}

tasks.withType<Javadoc>().configureEach {
    (options as StandardJavadocDocletOptions).addBooleanOption("Xdoclint:none", true)
}

lombok {
    version.set(catalog.version("lombok"))
}

dependencies {
    compileOnly(catalog.library("annotations"))

    testCompileOnly(catalog.library("annotations"))
    testImplementation(platform(catalog.library("junit-bom")))
    testImplementation(catalog.library("junit-jupiter"))
    testRuntimeOnly(catalog.library("junit-platform"))
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging {
        events("failed", "skipped")
        exceptionFormat = TestExceptionFormat.FULL
    }
}
