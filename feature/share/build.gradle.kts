plugins {
    alias(libs.plugins.molkkyboard.kmp.feature)
    alias(libs.plugins.roborazzi)
}

kotlin {
    android {
        namespace = "com.yogistudio.molkkyboard.feature.share"
        // Encodage vidéo : vrai encodeur matériel, testé sur émulateur ou téléphone.
        withDeviceTestBuilder { sourceSetTreeName = "test" }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
    sourceSets {
        // Partage Android (feuille de partage, galerie), mini-clip (Media3) et GIF : androidMain.
        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.activity.compose)
            implementation(libs.media3.transformer)
            implementation(libs.media3.effect)
            implementation(libs.media3.common)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.sqlite.framework)
            implementation(projects.core.database)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.junit4)
            implementation(libs.androidx.test.runner)
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

compose.resources {
    packageOfResClass = "com.yogistudio.molkkyboard.feature.share.resources"
}

roborazzi {
    outputDir.set(file("src/androidHostTest/screenshots"))
}
