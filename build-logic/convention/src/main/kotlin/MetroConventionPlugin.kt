import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Injection de dépendances par Metro (plugin du compilateur Kotlin, multiplateforme) : le graphe est vérifié à la
 * compilation, comme avec Hilt, sans réflexion ni traitement d'annotations.
 */
class MetroConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("dev.zacsweers.metro")
    }
}
