package com.yogistudio.molkkyboard.feature.setup

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo

@ContributesTo(AppScope::class)
interface SetupModule {
    @Binds
    val AvatarPhotos.photoStore: PhotoStore
}
