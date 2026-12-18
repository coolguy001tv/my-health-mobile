package com.coolguy.health.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuideNavStateTest {

    @Test
    fun `starts on home without a guide request`() {
        val state = GuideNavState()

        assertEquals(AppScreen.Home, state.screen)
        assertEquals(0, state.guideRequestId)
    }

    @Test
    fun `opening the guide records a request`() {
        val state = GuideNavState().openGuide()

        assertEquals(AppScreen.Guide, state.screen)
        assertEquals(1, state.guideRequestId)
    }

    @Test
    fun `a repeated guide request still advances so the page can return to the top`() {
        val first = GuideNavState().openGuide()
        val second = first.openGuide()

        assertEquals(AppScreen.Guide, second.screen)
        assertEquals(2, second.guideRequestId)
    }

    @Test
    fun `back returns home`() {
        val state = GuideNavState().openGuide().back()

        assertEquals(AppScreen.Home, state.screen)
        assertEquals(1, state.guideRequestId)
    }

    @Test
    fun `home entry after coming back opens a fresh guide`() {
        val state = GuideNavState().openGuide().back().openGuide()

        assertEquals(AppScreen.Guide, state.screen)
        assertEquals(2, state.guideRequestId)
    }

    @Test
    fun `launcher intent can return to home while preserving the counter`() {
        val guide = GuideNavState().openGuide()
        val home = guide.openHome()

        assertEquals(AppScreen.Home, home.screen)
        assertTrue(home.guideRequestId == guide.guideRequestId)
    }
}
