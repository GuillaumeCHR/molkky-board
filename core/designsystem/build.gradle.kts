plugins {
    alias(libs.plugins.molkkyboard.kmp.compose)
    alias(libs.plugins.roborazzi)
}

kotlin {
    android {
        namespace = "com.yogistudio.molkkyboard.core.designsystem"
    }
    sourceSets {
        // Catalogue du design system (`@Preview` pour Android Studio) : jamais appelé, retiré par R8 en release.
        androidMain.dependencies {
            implementation(libs.jetbrains.compose.ui.tooling.preview)
        }
        // Tests d'interface (captures Roborazzi, Robolectric) sur la cible Android.
        getByName("androidHostTest").dependencies {
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
            implementation(libs.junit4)
            implementation(libs.robolectric)
            implementation(libs.roborazzi)
            implementation(libs.roborazzi.compose)
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.androidx.compose.ui.test.junit4)
            implementation(libs.androidx.compose.ui.test.manifest)
        }
    }
}

compose.resources {
    // Ressources partagées avec les modules d'écrans (noms des modes de jeu, polices).
    publicResClass = true
    packageOfResClass = "com.yogistudio.molkkyboard.core.designsystem.resources"
}

roborazzi {
    // Captures de référence versionnées, relues à chaque validation visuelle.
    outputDir.set(file("src/androidHostTest/screenshots"))
}
