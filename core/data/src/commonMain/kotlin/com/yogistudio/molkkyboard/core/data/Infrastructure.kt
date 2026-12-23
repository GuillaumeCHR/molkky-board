package com.yogistudio.molkkyboard.core.data

/** Horloge injectable (millisecondes depuis l'époque Unix). */
fun interface TimeSource {
    fun now(): Long
}

/** Générateur d'identifiants (UUID) injectable. */
fun interface IdGenerator {
    fun newId(): String
}

/** Empreinte SHA-256, calculée par la bibliothèque cryptographique de la plateforme (aucune crypto maison). */
internal expect fun sha256(bytes: ByteArray): ByteArray

/** Fichiers propres à l'appareil (photos de joueurs, fichiers de partage temporaires). */
fun interface DeviceFiles {
    /** Supprime les photos de joueurs et les fichiers temporaires (« Supprimer toutes mes données »). */
    suspend fun deleteUserFiles()
}
