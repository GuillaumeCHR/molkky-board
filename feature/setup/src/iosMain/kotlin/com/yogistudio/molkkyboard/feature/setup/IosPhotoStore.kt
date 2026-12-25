package com.yogistudio.molkkyboard.feature.setup

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

/** Photos de joueurs : pas encore sur iOS (étape I3). Aucune photo n'est importée ; le joueur garde son emblème. */
@Inject
@ContributesBinding(AppScope::class)
class IosPhotoStore : PhotoStore {
    override suspend fun import(source: String, playerId: String): String? = null

    override suspend fun delete(playerId: String) = Unit
}
