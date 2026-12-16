import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("org.jlleitschuh.gradle.ktlint")
    id("com.vanniktech.maven.publish")
    id("org.jetbrains.dokka")
}

kotlin {
    jvmToolchain(11)
    jvm()
}

ktlint {
    val libs = rootProject.extensions.getByType<VersionCatalogsExtension>().named("libs")
    version.set(libs.findVersion("ktlintEngine").get().requiredVersion)
}

tasks.withType<Test>().configureEach {
    maxParallelForks = minOf(4, Runtime.getRuntime().availableProcessors())
}

dokka {
    dokkaSourceSets.configureEach {
        sourceLink {
            localDirectory.set(projectDir)
            remoteUrl("https://github.com/w2sv/KotlinUtils/blob/master/${project.name}")
            remoteLineSuffix.set("#L")
        }
    }
}

mavenPublishing {
    // Use module name as artifactId
    coordinates(
        artifactId = project.name,
        version = rootProject.version.toString()
    )
}
