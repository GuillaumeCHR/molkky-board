plugins {
    alias(libs.plugins.molkkyboard.kmp.android.library)
    alias(libs.plugins.molkkyboard.metro)
}

kotlin {
    android {
        namespace = "com.yogistudio.molkkyboard.core.datastore"
    }
    sourceSets {
        commonMain.dependencies {
            api(projects.core.model)
            api(libs.androidx.datastore.preferences.core)
            implementation(libs.kotlinx.coroutines.core)
        }
        // Fichier des réglages au même endroit qu'avant la migration (preferencesDataStoreFile).
        androidMain.dependencies {
            implementation(libs.androidx.datastore.preferences)
        }
        jvmTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}
