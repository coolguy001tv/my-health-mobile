package com.coolguy.health.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MicroBreakGuideContentTest {

    private val actions = MicroBreakGuideContent.actions

    @Test
    fun `guide opens with the two detailed actions followed by the two brief ones`() {
        assertEquals(
            listOf("收下巴", "肩胛后缩", "远眺 20 秒", "起身 2 分钟"),
            actions.map { it.title },
        )
    }

    @Test
    fun `detailed actions carry the full reference structure`() {
        for (action in actions.take(2)) {
            assertNotNull("${action.title} needs a benefit description", action.benefit)
            assertNotNull("${action.title} needs a figure", action.image)
            assertNotNull("${action.title} needs a stop note", action.caution)
            assertEquals(3, action.steps.size)
            assertTrue(action.keyPoints.isNotEmpty())
            assertTrue(action.commonMistakes.isNotEmpty())
            assertTrue(action.paragraphs.isEmpty())
        }
    }

    @Test
    fun `chin tuck spells out the hold time and repetition count`() {
        val chin = actions[0]

        assertTrue(chin.dose.contains("5–10 秒"))
        assertTrue(chin.dose.contains("5 次"))
        assertTrue(chin.steps.joinToString(" ").contains("5–10 秒"))
        assertTrue(chin.steps.joinToString(" ").contains("重复 5 次"))
    }

    @Test
    fun `scapula setting keeps the ten second hold from the reminder`() {
        val scapula = actions[1]

        assertTrue(scapula.dose.contains("10 秒"))
        assertTrue(scapula.steps.joinToString(" ").contains("10 秒"))
    }

    @Test
    fun `brief actions stay brief and do not need figures`() {
        for (action in actions.drop(2)) {
            assertNull(action.image)
            assertNull(action.benefit)
            assertEquals(2, action.paragraphs.size)
            assertTrue(action.steps.isEmpty())
        }
    }

    @Test
    fun `figures use the bundled asset paths`() {
        assertEquals(
            listOf("micro_break_guide/chin_tuck.webp", "micro_break_guide/scapular_retraction.webp"),
            actions.take(2).mapNotNull { it.image?.assetPath },
        )
        assertTrue(actions.take(2).all { it.image?.assetPath?.endsWith(".webp") == true })
    }

    @Test
    fun `both content and image sources remain visible in the guide data`() {
        assertTrue(MicroBreakGuideContent.contentSources.size >= 4)
        assertTrue(MicroBreakGuideContent.contentSources.any { it.contains("NHS") })
        assertEquals(2, MicroBreakGuideContent.imageSources.size)
        assertTrue(MicroBreakGuideContent.imageSources.all { it.contains("自制") })
        assertFalse(MicroBreakGuideContent.imageSources.any { it.contains("Summit Orthopedics") })
        assertFalse(MicroBreakGuideContent.imageSources.any { it.contains("HealthCentral") })
        assertFalse(MicroBreakGuideContent.DISCLAIMER.isBlank())
    }
}
