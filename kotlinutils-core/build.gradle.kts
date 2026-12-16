plugins {
    id("w2sv.kmp-library")
}

kotlin {
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}
