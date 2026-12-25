plugins {
    alias(libs.plugins.molkkyboard.kmp.android.library)
    alias(libs.plugins.molkkyboard.metro)
    alias(libs.plugins.room)
    alias(libs.plugins.ksp)
}

kotlin {
    android {
        namespace = "com.yogistudio.molkkyboard.core.database"
    }
    sourceSets {
        commonMain.dependencies {
            api(libs.androidx.room.runtime)
            implementation(libs.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            implementation(libs.androidx.sqlite.framework)
        }
        // iOS : SQLite embarqué dans l'app (aucune bibliothèque système à lier).
        iosMain.dependencies {
            implementation(libs.androidx.sqlite.bundled)
        }
        // Les tests tournent sur la JVM avec le SQLite embarqué (jamais livré dans l'app).
        jvmTest.dependencies {
            implementation(libs.androidx.room.testing)
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}

room {
    // Schémas exportés et versionnés : base des migrations et des tests de migration.
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    // Room génère, pour chaque plateforme, le code de la base et sa fabrique (MolkkyBoardDatabaseConstructor).
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspJvm", libs.androidx.room.compiler)
    add("kspIosArm64", libs.androidx.room.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room.compiler)
    if (providers.gradleProperty("molkky.checkCommon").isPresent) add("kspLinuxX64", libs.androidx.room.compiler)
}
