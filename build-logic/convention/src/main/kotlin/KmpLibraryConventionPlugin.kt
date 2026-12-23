import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Module Kotlin Multiplatform sans Android (logique métier) : code dans `commonMain`, tests dans `commonTest`
 * avec kotlin.test. Cible JVM pour l'instant : Android la consomme directement ; iOS s'ajoutera ici.
 */
class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = target.configureKmp()
}
