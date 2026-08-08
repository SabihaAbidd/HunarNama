plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

// Build outputs are redirected outside the OneDrive-synced project folder.
// OneDrive's Files-On-Demand sync intermittently locks/corrupts files under
// build/ while Gradle writes them, causing spurious IOExceptions mid-build.
val externalBuildRoot = file("${System.getProperty("user.home")}/.gradle-builds/HunarNama")
rootProject.layout.buildDirectory.set(externalBuildRoot.resolve("root"))
subprojects {
    layout.buildDirectory.set(externalBuildRoot.resolve(name))
}
