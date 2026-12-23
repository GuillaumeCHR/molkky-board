plugins {
    alias(libs.plugins.molkkyboard.kmp.android.library)
    alias(libs.plugins.molkkyboard.metro)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.yogistudio.molkkyboard.core.data"
    }
    sourceSets {
        commonMain.dependencies {
            api(projects.core.scoring)
            api(projects.core.sync)
            api(projects.core.stats)
            api(projects.core.datastore)
            implementation(projects.core.database)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
        // Les tests tournent sur la JVM avec le SQLite embarqué (jamais livré dans l'app).
        jvmTest.dependencies {
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}
