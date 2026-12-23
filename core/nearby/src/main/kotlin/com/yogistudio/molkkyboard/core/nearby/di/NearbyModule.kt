package com.yogistudio.molkkyboard.core.nearby.di

import com.yogistudio.molkkyboard.core.data.NearbyRouter
import com.yogistudio.molkkyboard.core.nearby.NearbyManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo

/** La partie à côté fournit le routage des saisies des parties partagées (voir `CommandGateway`). */
@ContributesTo(AppScope::class)
interface NearbyModule {
    @Binds
    val NearbyManager.nearbyRouter: NearbyRouter

    /** Lu par le service de premier plan, qu'Android crée lui-même (voir `HostService`). */
    val nearbyManager: NearbyManager
}
