package com.yogistudio.molkkyboard.feature.setup

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSLibraryDirectory
import platform.Foundation.NSSearchPathDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.writeToFile

/**
 * Photos de joueurs, facultatives et purement locales, dans `Library/avatars` (privé, absent de l'app Fichiers).
 * Le profil garde un chemin **relatif** (`avatars/<fichier>`) : le dossier de l'app change de chemin à chaque mise à
 * jour sur iOS, un chemin absolu ne survivrait pas. [photoModel] le résout au moment de l'affichage.
 */
@OptIn(ExperimentalForeignApi::class)
@SingleIn(AppScope::class)
@Inject
@ContributesBinding(AppScope::class)
class IosPhotoStore : PhotoStore {
    override suspend fun import(source: String, playerId: String): String? =
        withContext(Dispatchers.IO) {
            val manager = NSFileManager.defaultManager
            val library = AvatarFiles.library() ?: return@withContext null
            manager.createDirectoryAtPath(
                "$library/$DIR",
                withIntermediateDirectories = true,
                attributes = null,
                error = null,
            )
            delete(playerId, manager)
            // Un nom nouveau à chaque import : l'affichage (cache d'images) se met à jour.
            val name = "$DIR/$playerId-${NSDate().timeIntervalSince1970.toLong()}.jpg"
            val moved = manager.moveItemAtPath(source, toPath = "$library/$name", error = null)
            if (moved) name else null
        }

    override suspend fun delete(playerId: String) {
        withContext(Dispatchers.IO) { delete(playerId, NSFileManager.defaultManager) }
    }

    private fun delete(playerId: String, manager: NSFileManager) {
        val directory = AvatarFiles.library()?.let { "$it/$DIR" } ?: return
        manager
            .contentsOfDirectoryAtPath(directory, error = null)
            ?.filterIsInstance<String>()
            ?.filter { it.startsWith("$playerId-") }
            ?.forEach { manager.removeItemAtPath("$directory/$it", error = null) }
    }

    private companion object {
        const val DIR = "avatars"
    }
}

internal object AvatarFiles {
    fun library(): String? = directory(NSLibraryDirectory)

    /** Écrit la photo réduite dans `Caches/camera`, en attendant son import ; renvoie son chemin. */
    @OptIn(ExperimentalForeignApi::class)
    fun writeCapture(bytes: ByteArray): String? {
        val caches = directory(NSCachesDirectory) ?: return null
        val directory = "$caches/camera"
        NSFileManager.defaultManager.createDirectoryAtPath(
            directory,
            withIntermediateDirectories = true,
            attributes = null,
            error = null,
        )
        val path = "$directory/capture-${NSDate().timeIntervalSince1970.toLong()}.jpg"
        val written =
            bytes
                .usePinned { NSData.create(bytes = it.addressOf(0), length = bytes.size.convert()) }
                .writeToFile(path, atomically = true)
        return if (written) path else null
    }

    private fun directory(kind: NSSearchPathDirectory): String? =
        NSSearchPathForDirectoriesInDomains(kind, NSUserDomainMask, true).firstOrNull() as? String
}

/** Chemin relatif du profil (`avatars/…`) résolu dans le dossier actuel de l'app. */
internal actual fun photoModel(photoUri: String): Any =
    if (photoUri.startsWith("/") || "://" in photoUri) photoUri else "file://${AvatarFiles.library()}/$photoUri"
