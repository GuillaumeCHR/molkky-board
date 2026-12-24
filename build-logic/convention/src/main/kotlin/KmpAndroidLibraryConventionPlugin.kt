import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Module Kotlin Multiplatform qui a aussi du code Android (`androidMain`) : stockage, données, interface.
 * Cible Android (plugin AGP pour bibliothèque KMP) et cible JVM, qui porte les tests (`jvmTest`), plus
 * les cibles iOS de `configureKmp`. Le module ne déclare que son `namespace` (`kotlin { android { namespace = … } }`).
 */
class KmpAndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = target.configureKmpAndroid(native = true)
}

internal fun Project.configureKmpAndroid(native: Boolean) {
    configureKmp(native)
    pluginManager.apply("com.android.kotlin.multiplatform.library")
    // Android Lint sur le code de la bibliothèque (commun et androidMain) : sans ce plugin, seul le code des tests
    // est analysé. La CI lance `lintAndroidMain` en plus de `lintDebug`.
    pluginManager.apply("com.android.lint")
    androidTarget {
        compileSdk {
            version =
                release(libs.version("compileSdk").toInt()) {
                    minorApiLevel = libs.version("compileSdkMinor").toInt()
                }
        }
        minSdk = libs.version("minSdk").toInt()
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }
}

internal fun Project.androidTarget(block: KotlinMultiplatformAndroidLibraryTarget.() -> Unit) =
    extensions.configure<KotlinMultiplatformExtension> {
        (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android", block)
    }
