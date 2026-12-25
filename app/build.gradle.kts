import kotlinx.kover.gradle.plugin.dsl.CoverageUnit
import java.util.Properties

val minCoveragePercent = 80

// The upload key and its passwords stay out of git: keystore.properties is ignored and only
// exists on the machine that builds the Play Store bundle.
val releaseSigningConfigName = "release"
val releaseSigningPropertiesFile = rootProject.file("keystore.properties")
val releaseSigningProperties =
    Properties().apply {
        if (releaseSigningPropertiesFile.exists()) releaseSigningPropertiesFile.inputStream().use { load(it) }
    }

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
    alias(libs.plugins.kover)
}

android {
    namespace = "com.tk.callblocker"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.tk.callblocker"
        minSdk = 29
        targetSdk = 36
        versionCode = 2
        versionName = "1.1"
    }

    signingConfigs {
        if (releaseSigningPropertiesFile.exists()) {
            create(releaseSigningConfigName) {
                storeFile = file(releaseSigningProperties.getProperty("storeFile"))
                storePassword = releaseSigningProperties.getProperty("storePassword")
                keyAlias = releaseSigningProperties.getProperty("keyAlias")
                keyPassword = releaseSigningProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName(releaseSigningConfigName)
        }
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    // Lists the translated languages so Android 13+ offers them in the per-app language setting.
    androidResources {
        generateLocaleConfig = true
    }

    // Ships every translation in the base APK: a language picked only in the per-app setting
    // would otherwise be missing when Google Play installs just the device's language splits.
    bundle {
        language {
            enableSplit = false
        }
    }

    testOptions {
        unitTests.all { it.useJUnitPlatform() }
    }
}

kotlin {
    jvmToolchain(17)
}

ktlint {
    version.set(libs.versions.ktlint.get())
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
}

kover {
    reports {
        filters {
            excludes {
                classes(
                    "*.databinding.*",
                    "*.BuildConfig",
                    "*.R",
                    "*.R$*",
                    "com.tk.callblocker.CallBlockerApplication",
                    "com.tk.callblocker.CallBlockerService",
                    "com.tk.callblocker.AppContainerAccessKt",
                    "com.tk.callblocker.di.*",
                    "com.tk.callblocker.ui.*Activity",
                    "com.tk.callblocker.ui.*Activity$*",
                    "com.tk.callblocker.ui.*Adapter*",
                    "com.tk.callblocker.ui.SystemBarInsetsKt",
                    "com.tk.callblocker.data.platform.*",
                )
            }
        }
        verify {
            rule {
                bound {
                    minValue = minCoveragePercent
                    coverageUnits = CoverageUnit.LINE
                }
                bound {
                    minValue = minCoveragePercent
                    coverageUnits = CoverageUnit.BRANCH
                }
                bound {
                    minValue = minCoveragePercent
                    coverageUnits = CoverageUnit.INSTRUCTION
                }
            }
        }
    }
}

tasks.named("check") {
    dependsOn("koverVerify")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.timber)

    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.org.json)
}
