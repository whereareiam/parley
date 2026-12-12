import me.whereareiam.toolkit.publish.maven.extension.ToolkitPublishExtension

plugins {
    id("me.whereareiam.toolkit.publish.maven")
}

val publication = extensions.getByType<ToolkitPublishExtension>()

// Each published module declares its public name with toolkitPublish's artifactId: unique on its own, so a jar
// among others still says it is Parley's ("parley" or "parley-..."), and short and stable, so moving a folder never
// changes what a host writes. The POM describes the module with its description. Build files assign both after their
// plugins are applied, so they are checked once the project is evaluated.
afterEvaluate {
    if (description.isNullOrBlank())
        throw GradleException("$path is published and must declare a description")

    val artifactId = publication.artifactId.orNull
        ?: throw GradleException("$path is published and must declare its name: toolkitPublish { artifactId = \"parley-...\" }")
    if (artifactId != "parley" && !artifactId.startsWith("parley-"))
        throw GradleException("$path is published as $artifactId; a published name is parley or starts with parley-")

    publication.pom.name.set(artifactId)
}
