// Copyright (C) 2026 Nicholas Doglio
// SPDX-License-Identifier: MIT

import dev.detekt.gradle.Detekt
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.android.app)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.detekt)
}

kotlin {
    explicitApi()
    jvmToolchain(libs.versions.jdk.get().toInt())
}

ksp { arg("dagger.hilt.disableModulesHaveInstallInCheck", "true") }

android {
    namespace = "dev.whosnickdoglio.demo"
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.whosnickdoglio.demo"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
    lint {
        absolutePaths = false
        checkTestSources = true
        warningsAsErrors = true
        baseline = file("lint-baseline.xml")
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

tasks.withType<JavaCompile>().configureEach {
    sourceCompatibility = JavaVersion.VERSION_17.toString()
    targetCompatibility = JavaVersion.VERSION_17.toString()
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        allWarningsAsErrors = true
        jvmTarget = JvmTarget.JVM_17
    }
}

// https://github.com/google/ksp/issues/3328
tasks.withType<Detekt>().configureEach {
    val ksp = "ksp${name.removePrefix("detekt")}Kotlin"
    dependsOn(tasks.named { it == ksp })
}

dependencies {
    implementation(libs.androidx.activity)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core)
    implementation(libs.hilt.android)

    coreLibraryDesugaring(libs.desugar)

    ksp(libs.hilt.compiler)
    // https://github.com/google/dagger/issues/5415
    ksp(libs.kotlin.metadata)

    lintChecks(projects.lint.dagger)
    lintChecks(projects.lint.hilt)
}
