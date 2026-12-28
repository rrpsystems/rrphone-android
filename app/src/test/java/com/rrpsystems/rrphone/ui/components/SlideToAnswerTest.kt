package com.rrpsystems.rrphone.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class SlideToAnswerTest {
    @Test
    fun onlyALongSlideDecides() {
        assertEquals(SlideResult.Answer, slideResult(1f))
        assertEquals(SlideResult.Answer, slideResult(0.75f))
        assertEquals(SlideResult.Decline, slideResult(-0.75f))
        assertEquals(SlideResult.Decline, slideResult(-1f))
    }

    @Test
    fun touchOrShortSlideDoesNothing() {
        for (p in listOf(0f, 0.1f, -0.1f, 0.5f, -0.5f, 0.74f, -0.74f)) assertEquals(SlideResult.None, slideResult(p))
    }
}
