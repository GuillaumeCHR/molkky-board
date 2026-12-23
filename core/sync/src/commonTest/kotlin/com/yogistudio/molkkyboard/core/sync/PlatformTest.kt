package com.yogistudio.molkkyboard.core.sync

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Fonctions propres à chaque plateforme (`expect`/`actual`) dont dépendent les jetons et les horodatages. */
class PlatformTest {
    @Test
    fun `l'heure est en millisecondes depuis l'epoch`() {
        val now = currentTimeMillis()
        assertTrue(now > 1_767_225_600_000L, "après le 1er janvier 2026 : $now")
        assertTrue(currentTimeMillis() >= now)
    }

    @Test
    fun `les octets aleatoires ont la taille demandee et ne se repetent pas`() {
        val a = secureRandomBytes(32)
        val b = secureRandomBytes(32)
        assertEquals(32, a.size)
        assertFalse(a.contentEquals(b))
        assertEquals(0, secureRandomBytes(0).size)
    }
}
