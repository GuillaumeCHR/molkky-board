import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import java.io.File

/**
 * Réglages communs aux modules Kotlin Multiplatform : cible JVM (consommée par Android pour la logique pure,
 * et lieu des tests), tests `commonTest` avec kotlin.test sur JUnit Platform, qualité.
 */
internal fun Project.configureKmp(native: Boolean = true) {
    pluginManager.apply("org.jetbrains.kotlin.multiplatform")
    extensions.configure<KotlinMultiplatformExtension> {
        jvm {
            compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
        }
        // Contrôle sans Mac : `-Pmolkky.checkCommon` ajoute une cible Kotlin/Native (Linux) qui refuse, comme
        // le fera iOS, toute API Java restée dans `commonMain`. Jamais livrée. Compose n'existe pas pour Linux
        // natif : les modules d'interface sont contrôlés par leur cible JVM (Compose Desktop, sans API Android).
        if (native && providers.gradleProperty("molkky.checkCommon").isPresent) linuxX64()
        // iOS : iPhone (arm64) et simulateur sur Mac Apple Silicon. Les bibliothèques (klib) se compilent sur
        // n'importe quel système ; seule l'édition de liens de l'app (framework) demande un Mac (CI macOS).
        iosArm64()
        iosSimulatorArm64()
        sourceSets.getByName("commonTest").dependencies {
            implementation(libs.library("kotlin-test"))
        }
        // kotlin.test s'exécute sur JUnit Platform, aligné sur la version JUnit du projet (et non la sienne).
        sourceSets.getByName("jvmTest").dependencies {
            implementation(project.dependencies.platform(libs.library("junit-bom")))
            runtimeOnly(libs.library("junit-platform-launcher"))
        }
    }
    tasks.withType(Test::class.java).configureEach {
        useJUnitPlatform()
    }
    // Un module KMP n'a pas de tâche `test` : sans elle, `./gradlew test` (CI) sauterait ses tests en silence.
    tasks.register("test") {
        group = "verification"
        description = "Lance les tests de toutes les cibles (allTests)."
        dependsOn("allTests")
    }
    configureQuality()
    // detekt 1.23 ne connaît pas les source sets KMP : il analyse tous les dossiers Kotlin du module.
    extensions.configure<DetektExtension> {
        source.setFrom(file("src").listFiles().orEmpty().map { File(it, "kotlin") }.filter(File::isDirectory))
    }
}
