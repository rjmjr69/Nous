import org.cyclonedx.gradle.CyclonedxDirectTask

plugins {
    id("com.android.application") version "9.1.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.21" apply false
    id("com.google.devtools.ksp") version "2.3.15" apply false
    id("org.cyclonedx.bom") version "3.6.1"
}

allprojects {
    tasks.withType<CyclonedxDirectTask>().configureEach {
        // Include every app compile/runtime classpath (including test variants).
        includeConfigs = listOf("(?i).*compileclasspath", "(?i).*runtimeclasspath")
        // Never publish an SBOM that silently omits an unresolved dependency.
        failOnUnresolvedDependencies = true
    }
}
