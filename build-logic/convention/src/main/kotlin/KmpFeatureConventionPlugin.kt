import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Module d'écran (`feature:*`) en Compose Multiplatform : interface et ViewModels en `commonMain`, branchés sur le
 * design system et la couche de données, injection par Metro. Ce qui dépend d'Android (appareil photo, partage,
 * synthèse vocale…) reste en `androidMain`. Les features ne dépendent jamais les unes des autres.
 * Tests d'écrans (Robolectric, Roborazzi, Compose UI Test) sur la cible Android (`androidHostTest`).
 */
class KmpFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("molkkyboard.kmp.compose")
        pluginManager.apply("molkkyboard.metro")
        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.getByName("commonMain").dependencies {
                implementation(project(":core:designsystem"))
                implementation(project(":core:data"))
                implementation(libs.library("jetbrains-lifecycle-runtime-compose"))
                implementation(libs.library("jetbrains-lifecycle-viewmodel-compose"))
                implementation(libs.library("metrox-viewmodel-compose"))
            }
            sourceSets.getByName("androidHostTest").dependencies {
                implementation(project.dependencies.platform(libs.library("androidx-compose-bom")))
                implementation(libs.library("junit4"))
                implementation(libs.library("robolectric"))
                implementation(libs.library("roborazzi"))
                implementation(libs.library("roborazzi-compose"))
                implementation(libs.library("roborazzi-accessibility-check"))
                implementation(libs.library("androidx-test-core"))
                implementation(libs.library("androidx-test-ext-junit"))
                implementation(libs.library("androidx-compose-ui-test-junit4"))
                implementation(libs.library("androidx-compose-ui-test-manifest"))
                implementation(libs.library("kotlinx-coroutines-test"))
                implementation(libs.library("turbine"))
            }
        }
    }
}
