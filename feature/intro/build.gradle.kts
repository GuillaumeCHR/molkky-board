plugins {
    alias(libs.plugins.molkkyboard.kmp.compose)
    alias(libs.plugins.roborazzi)
}

kotlin {
    android {
        namespace = "com.yogistudio.molkkyboard.feature.intro"
    }
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.designsystem)
        }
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
    packageOfResClass = "com.yogistudio.molkkyboard.feature.intro.resources"
}

roborazzi {
    outputDir.set(file("src/androidHostTest/screenshots"))
}
