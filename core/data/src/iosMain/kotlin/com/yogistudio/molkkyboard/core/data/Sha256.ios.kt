package com.yogistudio.molkkyboard.core.data

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import platform.CoreCrypto.CC_SHA256
import platform.CoreCrypto.CC_SHA256_DIGEST_LENGTH

/** SHA-256 de CommonCrypto (bibliothèque du système). */
@OptIn(ExperimentalForeignApi::class)
internal actual fun sha256(bytes: ByteArray): ByteArray {
    val digest = UByteArray(CC_SHA256_DIGEST_LENGTH)
    // usePinned exige un tableau non vide pour addressOf(0) : un tableau d'un octet suffit, la longueur reste 0.
    val input = if (bytes.isEmpty()) ByteArray(1) else bytes
    input.usePinned { pinnedIn ->
        digest.usePinned { pinnedOut ->
            CC_SHA256(pinnedIn.addressOf(0), bytes.size.convert(), pinnedOut.addressOf(0))
        }
    }
    return digest.toByteArray()
}
