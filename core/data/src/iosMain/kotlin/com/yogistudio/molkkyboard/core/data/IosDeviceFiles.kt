package com.yogistudio.molkkyboard.core.data

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask

/**
 * Photos de joueurs (`Application Support/avatars`) et fichiers temporaires de partage et d'appareil photo
 * (`Caches`). Les sauvegardes du dossier Documents appartiennent à l'utilisateur : elles ne sont pas touchées.
 */
@Inject
@ContributesBinding(AppScope::class)
class IosDeviceFiles : DeviceFiles {
    @OptIn(ExperimentalForeignApi::class)
    override suspend fun deleteUserFiles() {
        val manager = NSFileManager.defaultManager
        listOfNotNull(
            directory(NSApplicationSupportDirectory)?.let { "$it/avatars" },
            directory(NSCachesDirectory)?.let { "$it/share" },
            directory(NSCachesDirectory)?.let { "$it/camera" },
        ).filter(manager::fileExistsAtPath)
            .forEach { manager.removeItemAtPath(it, error = null) }
    }

    private fun directory(kind: NSSearchPathDirectory): String? =
        NSSearchPathForDirectoriesInDomains(kind, NSUserDomainMask, true).firstOrNull() as? String
}
