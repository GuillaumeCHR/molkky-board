package com.yogistudio.molkkyboard.platform

import com.yogistudio.molkkyboard.core.data.RestoreReport

/** Sauvegarde dans un document choisi par l'utilisateur, et restauration depuis un tel document. */
interface BackupDocuments {
    /** Écrit la sauvegarde complète dans [uri] ; [DocumentAccessException] si le document est inaccessible. */
    suspend fun exportTo(uri: String)

    /**
     * Restaure depuis [uri] (en ajout seul) ; `RestoreException` si le fichier est refusé ou illisible.
     */
    suspend fun restoreFrom(uri: String): RestoreReport
}

/** Document impossible à ouvrir ou à écrire. */
class DocumentAccessException(
    cause: Throwable? = null,
) : Exception(cause)
