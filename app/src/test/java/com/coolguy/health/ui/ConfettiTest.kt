package com.coolguy.health.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ConfettiTest {

    // The frame the burst settles on is drawn forever; it must be empty or tiles linger.
    @Test
    fun `no piece is visible once the burst settles`() {
        for (delay in listOf(0f, MAX_DELAY_S / 2f, MAX_DELAY_S)) {
            assertEquals(0f, pieceAlpha(BURST_S, delay), 1e-6f)
        }
    }
}
