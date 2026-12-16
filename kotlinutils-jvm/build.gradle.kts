plugins {
    id("w2sv.kmp-library")
}

kotlin {
    sourceSets {
        jvmTest.dependencies { implementation(kotlin("test")) }
    }
}
