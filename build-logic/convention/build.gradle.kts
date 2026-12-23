plugins {
    `kotlin-dsl`
}

group = "com.yogistudio.molkkyboard.buildlogic"

kotlin {
    jvmToolchain(21)
}

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.compose.gradle.plugin)
    compileOnly(libs.ksp.gradle.plugin)
    implementation(libs.detekt.gradle.plugin)
    implementation(libs.ktlint.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "molkkyboard.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "molkkyboard.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "molkkyboard.android.compose"
            implementationClass = "AndroidComposeConventionPlugin"
        }
        register("androidFeature") {
            id = "molkkyboard.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("metro") {
            id = "molkkyboard.metro"
            implementationClass = "MetroConventionPlugin"
        }
        register("kmpLibrary") {
            id = "molkkyboard.kmp.library"
            implementationClass = "KmpLibraryConventionPlugin"
        }
        register("kmpFeature") {
            id = "molkkyboard.kmp.feature"
            implementationClass = "KmpFeatureConventionPlugin"
        }
        register("kmpCompose") {
            id = "molkkyboard.kmp.compose"
            implementationClass = "KmpComposeConventionPlugin"
        }
        register("kmpAndroidLibrary") {
            id = "molkkyboard.kmp.android.library"
            implementationClass = "KmpAndroidLibraryConventionPlugin"
        }
    }
}
