package com.yogistudio.molkkyboard.core.sync

import java.security.SecureRandom

private val secureRandom = SecureRandom()

internal actual fun currentTimeMillis(): Long = System.currentTimeMillis()

internal actual fun secureRandomBytes(size: Int): ByteArray = ByteArray(size).also(secureRandom::nextBytes)
