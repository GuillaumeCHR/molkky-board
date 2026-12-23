plugins {
    alias(libs.plugins.molkkyboard.kmp.feature)
    alias(libs.plugins.roborazzi)
}

kotlin {
    android {
        namespace = "com.yogistudio.molkkyboard.feature.history"
    }
    sourceSets {
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.sqlite.framework)
            implementation(projects.core.database)
        }
    }
}

compose.resources {
    packageOfResClass = "com.yogistudio.molkkyboard.feature.history.resources"
}

roborazzi {
    outputDir.set(file("src/androidHostTest/screenshots"))
}
