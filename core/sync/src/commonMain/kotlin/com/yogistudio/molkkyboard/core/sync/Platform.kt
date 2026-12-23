package com.yogistudio.molkkyboard.core.sync

/** Heure courante en millisecondes depuis l'epoch (horodatage des événements, expiration des jetons). */
internal expect fun currentTimeMillis(): Long

/** [size] octets d'un générateur aléatoire cryptographique du système. Jamais `kotlin.random.Random`. */
internal expect fun secureRandomBytes(size: Int): ByteArray
