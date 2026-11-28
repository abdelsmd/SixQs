import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.buildkonfig)
    alias(libs.plugins.kotlinxSerialization)
    alias(libs.plugins.room)
    alias(libs.plugins.ksp)
}

kotlin {

    // iOS
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    // Android
    android {
       namespace = "com.barakah354.sixqs.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()

       compilerOptions {
           jvmTarget = JvmTarget.JVM_17
       }

       androidResources {
           enable = true
       }

       withHostTest {
           isIncludeAndroidResources = true
       }

       withDeviceTestBuilder {
           sourceSetTreeName = "test"
       }.configure {
           instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
       }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)

            // Koin
            implementation(project.dependencies.platform(libs.koin.core))
            implementation(libs.koin.android)

            // Firebase
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.crashlytics)
            implementation(libs.firebase.analytics)
            implementation(libs.firebase.auth)
            implementation(libs.firebase.firestore)
            implementation(libs.firebase.ai)
            implementation(libs.firebase.ai.ondevice)
            implementation(libs.firebase.appcheck.debug)
            implementation(libs.firebase.config)
        }
        commonMain.dependencies {

            // Kotlin
            implementation(libs.kotlinx.serialization)
            implementation(libs.kotlinx.datetime)

            // Compose
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.extended.icons)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.viewmodelNav3)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.navigation3)
            implementation(libs.coil3.compose)
            implementation(libs.fontawesome)

            // Koin
            implementation(project.dependencies.platform(libs.koin.core))
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.koin.compose.viewmodel.navigation)

            // Data
            implementation(libs.multiplatform.settings)
            implementation(libs.ksafe)
            implementation(libs.room.runtime)
            implementation(libs.sqlite.bundled)

            // Maps
            implementation(libs.kmp.maps)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
    add("kspAndroid", libs.room.compiler)
    add("kspIosSimulatorArm64", libs.room.compiler)
    add("kspIosArm64", libs.room.compiler)
}

// Ensure target-specific schema locations to avoid inconsistency errors
afterEvaluate {
    tasks.filter { it.name.startsWith("kspKotlinAndroid") }.forEach {
        try {
            it.setProperty("arguments.room.schemaLocation", "$projectDir/schemas/android")
        } catch (_: Exception) {}
    }
    tasks.filter { it.name.startsWith("kspKotlinIos") }.forEach {
        try {
            it.setProperty("arguments.room.schemaLocation", "$projectDir/schemas/ios")
        } catch (_: Exception) {}
    }
}
