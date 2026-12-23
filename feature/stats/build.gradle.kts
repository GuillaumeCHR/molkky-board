plugins {
    alias(libs.plugins.molkkyboard.kmp.feature)
    alias(libs.plugins.roborazzi)
}

kotlin {
    android {
        namespace = "com.yogistudio.molkkyboard.feature.stats"
    }
    sourceSets {
        commonMain.dependencies {
            implementation(libs.vico.compose.m3)
            implementation(libs.kotlinx.datetime)
        }
        getByName("androidHostTest").dependencies {
            implementation(projects.core.database)
        }
    }
}

compose.resources {
    packageOfResClass = "com.yogistudio.molkkyboard.feature.stats.resources"
}

roborazzi {
    outputDir.set(file("src/androidHostTest/screenshots"))
}
