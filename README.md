# KotlinUtils

![Maven Central Version](https://img.shields.io/maven-central/v/io.github.w2sv/kotlinutils-core)
![GitHub release (latest by date including pre-releases)](https://img.shields.io/github/v/release/w2sv/KotlinUtils?include_prereleases)
[![Build](https://github.com/w2sv/KotlinUtils/actions/workflows/workflow.yaml/badge.svg)](https://github.com/w2sv/KotlinUtils/actions/workflows/workflow.yaml)
![GitHub](https://img.shields.io/github/license/w2sv/KotlinUtils)
[![API Reference](https://img.shields.io/badge/docs-API_reference-blue)](https://w2sv.github.io/KotlinUtils/)

KotlinUtils is a collection of reusable Kotlin utilities for collections, coroutines,
flows, and date and time operations. Core and coroutine utilities can be used from
common Kotlin code targeting JVM and iOS. The date and time utilities use Java APIs
and are available on JVM only.

**[Browse the Dokka API reference](https://w2sv.github.io/KotlinUtils/)** for signatures,
platform information, and source links. The examples below show how to get started.

## Modules

| Artifact                 | Targets                             | Provides                                                                                     |
|--------------------------|-------------------------------------|----------------------------------------------------------------------------------------------|
| `kotlinutils-core`       | JVM, iOS ARM64, iOS ARM64 simulator | Collection copies and filters, map updates, strings, and conditional values                  |
| `kotlinutils-coroutines` | JVM, iOS ARM64, iOS ARM64 simulator | StateFlow derivation, Flow collection and sharing, and cancellation-aware exception handling |
| `kotlinutils-jvm`        | JVM                                 | Java date, time, duration, and Unix timestamp helpers                                        |

## Installation

Each module can be consumed independently. Add only the modules you need to keep your dependencies minimal. All modules are available on Maven Central; replace <version> with a published version.

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("io.github.w2sv:kotlinutils-core:<version>")
    implementation("io.github.w2sv:kotlinutils-coroutines:<version>")
    implementation("io.github.w2sv:kotlinutils-jvm:<version>")
}
```

For a Kotlin Multiplatform project, place dependencies in the appropriate source sets.

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.w2sv:kotlinutils-core:<version>")
            implementation("io.github.w2sv:kotlinutils-coroutines:<version>")
        }
        jvmMain.dependencies {
            implementation("io.github.w2sv:kotlinutils-jvm:<version>")
        }
    }
}
```

### Version Catalog (`libs.versions.toml`)

```toml
[versions]
w2sv-kotlinutils = "<version>"

[libraries]
w2sv-kotlinutils-core = { module = "io.github.w2sv:kotlinutils-core", version.ref = "w2sv-kotlinutils" }
w2sv-kotlinutils-coroutines = { module = "io.github.w2sv:kotlinutils-coroutines", version.ref = "w2sv-kotlinutils" }
w2sv-kotlinutils-jvm = { module = "io.github.w2sv:kotlinutils-jvm", version.ref = "w2sv-kotlinutils" }
```

**build.gradle.kts:**

```kotlin
dependencies {
    implementation(libs.w2sv.kotlinutils.core)
    implementation(libs.w2sv.kotlinutils.coroutines)
    implementation(libs.w2sv.kotlinutils.jvm)
}
```

## Usage examples

The examples describe the current API. Check the release notes when using an older version.

<details>
<summary><strong>Conditional values and collection copies</strong></summary>

```kotlin
import com.w2sv.kotlinutils.copy
import com.w2sv.kotlinutils.makeIf

val items = listOf("milk", "bread")
val updated = items.copy {
    remove("bread")
    add("rice")
}
val labels = mapOf("milk" to "Milk").copy { put("rice", "Rice") }
val banner = makeIf(updated.size > 1) { updated.joinToString() }
```

The copies have independent collection structures and share element references.
`makeIf` evaluates its block only when the condition is true.

</details>

<details>
<summary><strong>Map updates and Boolean flags</strong></summary>

```kotlin
import com.w2sv.kotlinutils.toggle
import com.w2sv.kotlinutils.trueKeysSet
import com.w2sv.kotlinutils.update
import com.w2sv.kotlinutils.updateOrPut

val counts = mutableMapOf<String, Int?>("milk" to 2)
counts.update("milk") { it?.plus(1) }
counts.updateOrPut("rice", transform = { it?.plus(1) }, defaultValue = { 1 })
counts.updateOrPut("milk", transform = { null }, defaultValue = { 1 })

val flags = mutableMapOf("notifications" to false)
flags.toggle("notifications")
val enabled = flags.trueKeysSet()
```

`update` reads with `getValue`. `updateOrPut` uses its default for missing keys or
existing null values. In the example the final update stores null for `milk`.

</details>

<details>
<summary><strong>Derived StateFlow values</strong></summary>

```kotlin
import com.w2sv.kotlinutils.coroutines.flow.combineStates
import com.w2sv.kotlinutils.coroutines.flow.mapState
import kotlinx.coroutines.flow.MutableStateFlow

val query = MutableStateFlow("  rice ")
val count = MutableStateFlow(3)
val normalizedQuery = query.mapState { it.trim() }
val summary = combineStates(normalizedQuery, count) { term, size -> "$term ($size)" }

check(summary.value == "rice (3)")
```

Reading `value` derives it synchronously. Each collector subscribes to the upstream
flows independently. Concurrent changes to different inputs are not read atomically.

</details>

<details>
<summary><strong>Cancellation-aware exception handling</strong></summary>

```kotlin
import com.w2sv.kotlinutils.coroutines.runCatchingCancellable
import com.w2sv.kotlinutils.coroutines.runOrHandle

suspend fun loadCount(load: suspend () -> Int): Int =
    runCatchingCancellable { load() }.getOrElse { 0 }

suspend fun refresh(load: suspend () -> Unit, report: (Exception) -> Unit) {
    runOrHandle(onFailure = report) { load() }
}
```

Both helpers rethrow cancellation. `runCatchingCancellable` wraps ordinary exceptions
in a `Result`, while `runOrHandle` sends them to a failure callback.

</details>

<details>
<summary><strong>Launch collection and emission</strong></summary>

```kotlin
import com.w2sv.kotlinutils.coroutines.flow.collectLatestOn
import com.w2sv.kotlinutils.coroutines.flow.collectOn
import com.w2sv.kotlinutils.coroutines.flow.emit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow

suspend fun publish(scope: CoroutineScope): List<Job> {
    val events = MutableSharedFlow<String>(replay = 1)
    val logging = events.collectOn(scope) { println(it) }
    val rendering = events.collectLatestOn(scope) { println("Render $it") }
    events.emit("Ready", scope).join()
    return listOf(logging, rendering)
}
```

Both collection helpers return jobs the caller can cancel. `collectLatestOn`
cancels the previous action when a new value arrives. Joining the emission job
waits for the emission coroutine, and the collectors have their own lifetimes.

</details>

<details>
<summary><strong>Maps of flows</strong></summary>

```kotlin
import com.w2sv.kotlinutils.coroutines.flow.enabledKeys
import com.w2sv.kotlinutils.coroutines.flow.mapValuesToCurrentValue
import com.w2sv.kotlinutils.coroutines.flow.statesIn
import com.w2sv.kotlinutils.coroutines.flow.valueEnabledKeys
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOf

suspend fun readFlags(scope: CoroutineScope) {
    val flags = mapOf("notifications" to flowOf(true))
    println(flags.enabledKeys()) // Collects the first value of each flow.
    val states = flags.statesIn(scope, SharingStarted.Eagerly, initialValue = false)
    println(states.mapValuesToCurrentValue()) // Reads each current value.
    println(states.valueEnabledKeys()) // Reads keys whose current value is true.
}
```

`statesIn` shares each entry in the supplied scope. An immediate read can
still see the initial value.

</details>

<details>
<summary><strong>JVM date and time</strong></summary>

```kotlin
import com.w2sv.kotlinutils.jvm.dateTimeNow
import com.w2sv.kotlinutils.jvm.durationBetween
import com.w2sv.kotlinutils.jvm.localDateTimeFromSecondsUnixTimestamp
import com.w2sv.kotlinutils.jvm.toSecondsCompat
import java.time.ZoneOffset

val label = dateTimeNow("yyyy-MM-dd")
val start = localDateTimeFromSecondsUnixTimestamp(1_700_000_000, ZoneOffset.UTC)
val elapsed = start.durationBetween(start.plusSeconds(75))
check(elapsed.toSecondsCompat() == 15L)
```

`dateTimeNow` uses the system time zone. `durationBetween` works with local
date-times, and `toSecondsCompat` returns the seconds component of a duration.

</details>

## License

Licensed under the Apache License 2.0.
