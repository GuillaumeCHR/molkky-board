import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("com.google.dagger.hilt.android")
        dependencies {
            add("implementation", libs.library("hilt-android"))
            add("ksp", libs.library("hilt-compiler"))
        }
        // Temporaire (migration KMP, étape M0) : Dagger 2.61 lit les métadonnées Kotlin avec
        // kotlin-metadata-jvm 2.3.21, qui refuse celles de Kotlin 2.5. On l'aligne sur la version du
        // compilateur jusqu'au remplacement de Hilt par Metro (étape M2).
        configurations.configureEach {
            resolutionStrategy.eachDependency {
                if (requested.group == "org.jetbrains.kotlin" && requested.name == "kotlin-metadata-jvm") {
                    useVersion(libs.version("kotlin"))
                }
            }
        }
    }
}
