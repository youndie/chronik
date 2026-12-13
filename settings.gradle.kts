rootProject.name = "chronik"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        // First, and filtered: an error from any repository in front of it (Central answers GitHub
        // runners 429) fails the plugin lookup as "was not found", with no status code, though the
        // plugin is right here. See sborka's docs/migration.md.
        // Written out by hand, and it has to be: `pluginManagement` is evaluated before any settings
        // plugin is applied — including the sborka one, which is fetched through it.
        maven("https://reposilite.kotlin.website/snapshots") {
            name = "wip-snapshots"
            content {
                // One group, and it is the only one there can be. The portfolio's move to
                // `io.github.youndie` is finished: nothing this build resolves is under
                // `ru.workinprogress` any more, and a filter naming a group the server is never asked
                // about reads as a dependency that is still there.
                includeGroupByRegex("io\\.github\\.youndie.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    // Repositories with content filters, the shared catalog, and the shared publishing contract.
    // Taking these rather than hand-rolling was decided by finding, an hour after writing one by
    // hand, that the shared version already carried the same defect and its fix: a `kotlin("jvm")`
    // module whose publish task reports success and uploads nothing.
    id("io.github.youndie.sborka.settings") version "0.5.0.142"
}

// The primitive: the three operations, the contracts of storage and of the sink, the worker.
// Knows no SQL and executes nobody's code — only the fact "it is time" leaves it.
include(":chronik-core")

// The only module that knows SQL. Owns the table, the selection and the lease; ships no DDL and no
// driver, because choosing those is the application's decision.
include(":chronik-postgres")

// The handover stand's worker. Not published and not part of the library: it exists so that
// `dev/check-handover.sh` has a real process to kill.
include(":dev-worker")
project(":dev-worker").projectDir = file("dev/worker")

// The measurement stand. Not published: it exists to produce the numbers in docs/benchmarking.md,
// and a number without the stand that produced it is not a measurement.
include(":chronik-benchmark")

// The second backend, and the first one that runs where the JVM does not: SQLite through sqlx4k.
//
// NAMED FOR BOTH THE LIBRARY AND THE DIALECT, because both are choices a consumer has to make. A
// module per driver is not a preference either: a Kotlin/Native binary that links two of sqlx4k's
// drivers does not link at all, so `-postgres` beside this one would have to be a separate artefact
// whatever the code looked like. This one carries no driver of its own — it takes the one the
// application opened — so the module that names SQLite in its SQL does not force SQLite's Rust
// runtime onto a build that wanted another.
include(":chronik-sqlx4k-sqlite")

// The corpus of cases every storage implementation has to satisfy. Written while there is only one
// implementation, on purpose: a corpus written after the second describes the intersection of the
// two rather than the contract.
include(":chronik-conformance")
