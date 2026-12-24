import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Module Kotlin Multiplatform sans Android (logique métier) : code dans `commonMain`, tests dans `commonTest`
 * avec kotlin.test. Cibles JVM (consommée directement par Android) et iOS (`configureKmp`).
 */
class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = target.configureKmp()
}
