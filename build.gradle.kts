plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.detekt) apply false
}

tasks.register("qualityCheck") {
    group = "verification"
    description = "Runs ktlint, detekt, Android lint, and unit tests across :app."
    dependsOn(":app:ktlintCheck", ":app:detekt", ":app:lintDebug", ":app:testDebugUnitTest")
}
