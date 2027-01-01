package com.moqiu.moglass.components

import org.junit.Assert.*
import org.junit.Test

class ScaleTest {
    private val scale=SliderScale(0f..1f,GlasmioSliderTrackConfiguration(5))
    @Test fun detents() {
        assertEquals(.75f,scale.select(.73f),.0001f)
        assertEquals(.5f,scale.select(.56f),.0001f)
    }
    @Test fun clampEnds() {
        assertEquals(0f,scale.select(-2f),0f)
        assertEquals(1f,scale.select(4f),0f)
    }
    @Test fun continuous() {
        val s=SliderScale(0f..1f,null)
        for(i in 0..1000) assertEquals(i/1000f,s.select(i/1000f),0f)
    }
    @Test(expected=IllegalArgumentException::class)
    fun invalidTick() { GlasmioSliderTrackConfiguration.Tick(Float.NaN) }
}
