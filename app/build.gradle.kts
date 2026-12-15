import java.util.Properties
import org.gradle.api.tasks.Copy
import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

// Robolectric downloads its android-all jar with its own Maven fetcher on the
// first test run. Resolve the same jar through Gradle instead and point the
// test JVM at it, so tests never open a network connection. Pre-instrumented
// build 7 is the one Robolectric 4.18 uses for API 34.
val robolectricSdk by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
}
dependencies {
    add(robolectricSdk.name, "org.robolectric:android-all-instrumented:14-robolectric-10818077-i7")
}
val robolectricSdkDir = layout.buildDirectory.dir("robolectric-sdk")
val prepareRobolectricSdk = tasks.register<Copy>("prepareRobolectricSdk") {
    from(robolectricSdk)
    into(robolectricSdkDir)
}

tasks.withType<Test>().configureEach {
    dependsOn(prepareRobolectricSdk)
    systemProperty("robolectric.dependency.dir", robolectricSdkDir.get().asFile.absolutePath)
}

// Keep animation specs centralized. A genuinely exceptional hard-coded spec
// must carry a nearby @MotionOverride(reason = "...") annotation.
// The :motion module is the library and is allowed to define raw specs.
tasks.register("checkMotionSpecs") {
    group = "verification"
    description = "Rejects raw animation specs outside :motion module without a documented override."
    val kotlinFiles = layout.projectDirectory.dir("src/main/java").asFileTree.matching {
        include("**/*.kt")
    }
    doLast {
        val rawSpec = Regex("""\b(?:tween|spring|keyframes|infiniteRepeatable)\s*\(""")
        val violations = mutableListOf<String>()
        kotlinFiles.forEach { file ->
            val lines = file.readLines()
            lines.forEachIndexed { index, line ->
                if (!rawSpec.containsMatchIn(line)) return@forEachIndexed
                val context = lines.drop(maxOf(0, index - 6)).take(7).joinToString("\n")
                if (!context.contains("@MotionOverride(")) {
                    violations += "${file.relativeTo(projectDir)}:${index + 1}: ${line.trim()}"
                }
            }
        }
        if (violations.isNotEmpty()) {
            throw GradleException(
                "Raw animation specs outside :motion module require @MotionOverride:\n" +
                    violations.joinToString("\n"),
            )
        }
    }
}

val launcherConfig = Properties().apply {
    rootProject.file("config/launcher.properties").inputStream().use { load(it) }
}
val launcherTimeoutKey = "ECLIPSE_NETWORK_TIMEOUT_MS"
val launcherStringKeys = launcherConfig.stringPropertyNames()
    .filter { it != launcherTimeoutKey }
    .sorted()

fun launcherValue(name: String): String = providers.environmentVariable(name)
    .orElse(providers.gradleProperty(name))
    .orElse(providers.provider { launcherConfig.getProperty(name) })
    .get()
    .also { value -> check(value.isNotBlank()) { "Missing public launcher config: $name" } }

fun launcherString(name: String): String {
    val escaped = launcherValue(name).replace("\\", "\\\\").replace("\"", "\\\"")
    return "\"$escaped\""
}

android {
    namespace = "me.shadow.eclipselauncher"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "me.shadow.eclipselauncher"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        launcherStringKeys.forEach { name ->
            buildConfigField("String", name, launcherString(name))
        }
        buildConfigField("long", launcherTimeoutKey, "${launcherValue(launcherTimeoutKey)}L")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            isDebuggable = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
        viewBinding = false
        dataBinding = false
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "2.0.0"
        // Pass opt-in flags to K2 Compose compiler
        freeCompilerArgs.addAll(
            "-opt-in=kotlin.RequiresOptIn",
            "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=androidx.compose.ui.ExperimentalComposeUiApi",
            "-opt-in=androidx.compose.animation.ExperimentalAnimationApi"
        )
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1,LICENSE,LICENSE.txt,NOTICE,NOTICE.txt}"
        }
    }

    testOptions {
        unitTests {
            // Robolectric needs the merged app resources/manifest for the real dialog tests.
            isIncludeAndroidResources = true
            all { it.maxHeapSize = "2g" }
        }
    }
}

// Configure all Kotlin compile tasks with opt-in for K2 Compose compiler
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        optIn.addAll(
            "kotlin.RequiresOptIn",
            "kotlinx.coroutines.ExperimentalCoroutinesApi",
            "androidx.compose.material3.ExperimentalMaterial3Api",
            "androidx.compose.foundation.ExperimentalFoundationApi",
            "androidx.compose.ui.ExperimentalComposeUiApi"
        )
        freeCompilerArgs.addAll(
            "-opt-in=kotlin.RequiresOptIn",
            "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=androidx.compose.ui.ExperimentalComposeUiApi",
            "-opt-in=androidx.compose.animation.ExperimentalAnimationApi"
        )
    }
}

// Top-level kotlin configuration for Compose compiler (K2) opt-in
kotlin {
    compilerOptions {
        optIn.addAll(
            "kotlin.RequiresOptIn",
            "kotlinx.coroutines.ExperimentalCoroutinesApi",
            "androidx.compose.material3.ExperimentalMaterial3Api",
            "androidx.compose.foundation.ExperimentalFoundationApi",
            "androidx.compose.ui.ExperimentalComposeUiApi"
        )
        freeCompilerArgs.addAll(
            "-opt-in=kotlin.RequiresOptIn",
            "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=androidx.compose.ui.ExperimentalComposeUiApi",
            "-opt-in=androidx.compose.animation.ExperimentalAnimationApi"
        )
    }
}

dependencies {
    implementation(project(":pose-math"))
    implementation(project(":skinwalker"))
    api(project(":motion"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    api(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)

    implementation(libs.dagger.hilt.android)
    ksp(libs.dagger.hilt.android.compiler)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.sqlite)
    implementation(libs.sqlcipher.android)
    ksp(libs.androidx.room.compiler)

    implementation(libs.mmkv)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.ktor3)

    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.okhttp)
    implementation(libs.okio)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation("io.ktor:ktor-client-mock:3.6.1")
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.junit)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
