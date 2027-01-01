package com.moqiu.moglass.demo

import org.junit.Test
import org.junit.Assert.*

class FramesTest {
    @Test fun quantiles() {
        val f=Frames(0)
        for(i in 1..100) f.add(i*1000000L,16000000,if(i==5) 2 else 0)
        val s=f.sample(2000)
        assertEquals(50f,s.fps,0f)
        assertEquals(50.5,s.mean,0.0)
        assertEquals(95.0,s.p95,0.0)
        assertEquals(99.0,s.p99,0.0)
        assertEquals(84,s.jank)
        assertEquals(2,s.lost)
    }
    @Test fun resetAfterIdle() {
        val f=Frames(0)
        f.add(8000000,8000000,0)
        assertEquals(0,f.sample(1000).jank)
        assertEquals(Stats(0f,0.0,0.0,0.0,0,0),f.sample(2000))
    }
    @Test fun catalog() {
        assertEquals(43,all.distinct().size)
        assertEquals(6,groups.size)
    }
}
