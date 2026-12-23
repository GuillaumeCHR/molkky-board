import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Module Kotlin Multiplatform qui a aussi du code Android (`androidMain`) : stockage, données, interface.
 * Cible Android (plugin AGP pour bibliothèque KMP) et cible JVM, qui porte les tests (`jvmTest`) ; iOS
 * s'ajoutera ici. Le module ne déclare que son `namespace` (`kotlin { android { namespace = … } }`).
 */
class KmpAndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = target.configureKmpAndroid(native = true)
}

internal fun Project.configureKmpAndroid(native: Boolean) {
    configureKmp(native)
    pluginManager.apply("com.android.kotlin.multiplatform.library")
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
