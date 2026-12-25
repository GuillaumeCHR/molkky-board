package com.yogistudio.molkkyboard.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path.Companion.toPath
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@ContributesTo(AppScope::class)
interface DataStoreModule {
    /** Réglages dans « Application Support », à côté de la base (privés, absents de l'app Fichiers). */
    @Provides
    @SingleIn(AppScope::class)
    fun preferences(): DataStore<Preferences> =
        PreferenceDataStoreFactory.createWithPath(
            produceFile = { "${applicationSupportPath()}/settings.preferences_pb".toPath() },
        )
}

@OptIn(ExperimentalForeignApi::class)
private fun applicationSupportPath(): String {
    val url =
        NSFileManager.defaultManager.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        )
    return requireNotNull(url?.path) { "Application Support indisponible" }
}
