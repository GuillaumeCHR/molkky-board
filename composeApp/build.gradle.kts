// Interface de l'app en Compose Multiplatform : navigation, accueil, réglages, à propos, aide, et les écrans des
// modules feature:*. Ce qui est propre à Android (partie à côté, feuille de partage, licences, notifications…) est
// fourni par l'app Android (:app) au travers de PlatformUi, ou implémenté en androidMain.
plugins {
    alias(libs.plugins.molkkyboard.kmp.feature)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.yogistudio.molkkyboard.app"
    }
    // Framework iOS que l'app Swift (`iosApp`) intègre ; statique, donc lié dans l'exécutable de l'app.
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.scoring)
            implementation(projects.feature.intro)
            implementation(projects.feature.setup)
            implementation(projects.feature.game)
            implementation(projects.feature.history)
            implementation(projects.feature.stats)
            implementation(libs.jetbrains.navigation.compose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)
        }
        // Metro assemble le graphe iOS depuis les modules visibles à la compilation : la base Room et les réglages y
        // contribuent leurs versions iOS (dépendances internes de core:data, invisibles sinon).
        iosMain.dependencies {
            implementation(projects.core.data)
            implementation(projects.core.database)
            implementation(projects.core.datastore)
        }
        androidMain.dependencies {
            // Même version de Jetpack Navigation qu'avant la migration (la version JetBrains 2.10.0 tire la 2.10.0).
            implementation(libs.androidx.navigation.compose)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.appcompat)
            implementation(libs.androidx.core.ktx)
        }
    }
}

compose.resources {
    packageOfResClass = "com.yogistudio.molkkyboard.app.resources"
    // Public : l'app Android lit aussi quelques textes de ce module.
    publicResClass = true
}
