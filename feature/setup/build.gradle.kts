plugins {
    alias(libs.plugins.molkkyboard.kmp.feature)
    alias(libs.plugins.roborazzi)
}

kotlin {
    android {
        namespace = "com.yogistudio.molkkyboard.feature.setup"
    }
    sourceSets {
        commonMain.dependencies {
            implementation(libs.coil.compose)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.sqlite.framework)
            implementation(projects.core.database)
        }
    }
}

compose.resources {
    packageOfResClass = "com.yogistudio.molkkyboard.feature.setup.resources"
}

roborazzi {
    outputDir.set(file("src/androidHostTest/screenshots"))
}
