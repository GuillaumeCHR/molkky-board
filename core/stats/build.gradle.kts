plugins {
    alias(libs.plugins.molkkyboard.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.scoring)
        }
    }
}
