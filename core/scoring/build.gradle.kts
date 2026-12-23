import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

plugins {
    alias(libs.plugins.molkkyboard.kmp.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kover)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.model)
        }
    }
}

dependencies {
    // Couverture de core:model mesurée ici : ses types sont exercés par les tests du moteur.
    kover(projects.core.model)
}

kover {
    reports {
        filters {
            excludes {
                // Classes de données sérialisables : sans logique, leur code est généré par kotlinx-serialization.
                annotatedBy("kotlinx.serialization.Serializable")
                // Copies de compatibilité des méthodes par défaut des interfaces (`GameMode`), générées par Kotlin et
                // jamais appelées : le code exécuté est celui de l'interface, mesuré normalement.
                classes("*\$DefaultImpls")
                // Réglages utilisateur : testés avec DataStore (core:datastore), hors du périmètre du moteur.
                classes(
                    "com.yogistudio.molkkyboard.core.model.UserSettings",
                    "com.yogistudio.molkkyboard.core.model.InputMode",
                    "com.yogistudio.molkkyboard.core.model.ThemeMode",
                )
            }
        }
        verify {
            rule("Moteur de score entièrement couvert") {
                minBound(100, CoverageUnit.LINE)
                // Les seules branches non couvertes sont inatteignables : tests de nullité générés par Kotlin sur
                // des identifiants (`turn` est non nul en cours de manche) et cas « liste vide » de `minOf`/`maxOf`
                // (une manche en cours a toujours au moins deux équipes en lice). Depuis Kotlin 2.5.0, chaque `when`
                // exhaustif sur un type scellé ajoute en plus une branche par défaut inatteignable
                // (NoWhenBranchMatchedException) que Kover 0.9.11 ne filtre pas : seuil ramené de 97 à 95 %
                // (95,4 % mesurés, aucun test ni code modifié), à remonter quand Kover saura les ignorer.
                minBound(95, CoverageUnit.BRANCH)
            }
        }
    }
}
