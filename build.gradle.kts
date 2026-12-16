import nl.littlerobots.vcu.plugin.resolver.VersionSelectors

plugins {
    alias(libs.plugins.kmp) apply false
    alias(libs.plugins.ktlint)
    alias(libs.plugins.dokka)
    alias(libs.plugins.versionCatalogUpdate)
}

ktlint {
    version.set(libs.versions.ktlintEngine)
}

dependencies {
    dokka(project(":kotlinutils-core"))
    dokka(project(":kotlinutils-coroutines"))
    dokka(project(":kotlinutils-jvm"))
}

versionCatalogUpdate {
    versionSelector(VersionSelectors.PREFER_STABLE)
}

// Set version from $ROOT/version.txt, which is created or updated when running the make publish routine
rootProject.file("version.txt")
    .takeIf { it.exists() }
    ?.readText()
    ?.trim()
    ?.let { version = it }
