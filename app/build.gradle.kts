import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

val minCoveragePercent = 80

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
    alias(libs.plugins.kover)
}

android {
    namespace = "com.tk.callblocker"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.tk.callblocker"
        minSdk = 29
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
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
                    "com.tk.callblocker.ui.*Adapter*",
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
