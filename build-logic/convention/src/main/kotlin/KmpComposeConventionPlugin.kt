import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Module d'interface en Compose Multiplatform : cibles Android et JVM (la cible JVM, Compose Desktop, sert de
 * contrôle que `commonMain` n'utilise aucune API Android ; iOS s'ajoutera ici). Ressources communes
 * (`composeResources` : textes, polices, fichiers) et ressources Android activées pour qu'elles soient livrées.
 * Les tests d'interface (Robolectric, Roborazzi) tournent sur la cible Android (`androidHostTest`).
 */
class KmpComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        configureKmpAndroid(native = false)
        pluginManager.apply("org.jetbrains.compose")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        androidTarget {
            androidResources.enable = true
            withHostTestBuilder {}.configure { isIncludeAndroidResources = true }
        }
        // Tests d'interface Robolectric en JUnit 4, sur JDK 21 (accès à jdk.internal.access), comme les modules Android.
        tasks.withType(Test::class.java).matching { it.name == "testAndroidHostTest" }.configureEach {
            useJUnit()
            jvmArgs(
                "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED",
                "--add-exports=java.base/jdk.internal.access=ALL-UNNAMED",
            )
            maxHeapSize = "1536m"
        }
        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.getByName("commonMain").dependencies {
                api(libs.library("jetbrains-compose-runtime"))
                api(libs.library("jetbrains-compose-foundation"))
                api(libs.library("jetbrains-compose-ui"))
                api(libs.library("jetbrains-compose-material3"))
                api(libs.library("jetbrains-compose-components-resources"))
            }
        }
    }
}
