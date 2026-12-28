import java.io.StringReader
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
}

android {
    namespace = "com.notecalculator.app"

    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.notecalculator.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    val keystorePropsText = providers
        .fileContents(rootProject.layout.projectDirectory.file("keystore.properties"))
        .asText
        .orNull
    val keystoreProps = Properties().apply {
        if (!keystorePropsText.isNullOrBlank()) {
            load(StringReader(keystorePropsText))
        }
    }

    fun resolveSigningValue(propKey: String, envKey: String): String? =
        keystoreProps.getProperty(propKey)?.trim()?.takeIf(String::isNotEmpty)
            ?: providers.environmentVariable(envKey).orNull?.trim()?.takeIf(String::isNotEmpty)

    val releaseStorePath = resolveSigningValue("storeFile", "NOTE_CALC_STORE_FILE")
    val releaseStorePassword = resolveSigningValue("storePassword", "NOTE_CALC_STORE_PASSWORD")
    val releaseKeyAlias = resolveSigningValue("keyAlias", "NOTE_CALC_KEY_ALIAS")
    val releaseKeyPassword = resolveSigningValue("keyPassword", "NOTE_CALC_KEY_PASSWORD")
    val signingValues = listOf(releaseStorePath, releaseStorePassword, releaseKeyAlias, releaseKeyPassword)
    val hasAnySigningValue = signingValues.any { it != null }
    val hasReleaseSigning = signingValues.all { it != null }
    check(!hasAnySigningValue || hasReleaseSigning) {
        "Incomplete release signing config: provide all of storeFile/storePassword/keyAlias/keyPassword " +
            "via keystore.properties or NOTE_CALC_* environment variables."
    }

    signingConfigs {
        if (hasReleaseSigning) {
            val resolvedStoreFile = rootProject.file(requireNotNull(releaseStorePath))
            check(resolvedStoreFile.isFile) {
                "Release keystore file not found: ${resolvedStoreFile.absolutePath}"
            }
            create("release") {
                storeFile = resolvedStoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            } else {
                logger.info("Release signing config not provided; assembleRelease will emit an unsigned APK.")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    lint {
        abortOnError = true
        warningsAsErrors = true
        checkAllWarnings = true
        checkReleaseBuilds = true
        // targetSdk = 35 is intentionally pinned per ARCHITECTURE.md while compileSdk = 37.1
        disable += setOf(
            "GradleDependency",
            "NewerVersionAvailable",
            "AndroidGradlePluginVersion",
            "OldTargetApi"
        )
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        allWarningsAsErrors.set(true)
    }
}

ktlint {
    android.set(true)
    ignoreFailures.set(false)
}

detekt {
    buildUponDefaultConfig = true
    parallel = true
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.compose.unstyled.core)
    implementation(libs.compose.unstyled.theming)

    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)

    lintChecks(libs.compose.lint.checks)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
