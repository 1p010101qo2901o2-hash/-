package com.example

import com.example.hardware.GestureRecognizer
import com.example.hardware.GestureRecognizer.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class GestureRecognizerTest {

    @Test
    fun recognizesV() {
        val pts = mutableListOf<Point>()
        for (i in 0..20) pts.add(Point(i * 5f, i * 10f))
        for (i in 1..20) pts.add(Point(100f + i * 5f, 200f - i * 10f))
        val res = GestureRecognizer.recognize(pts, target = "V")
        assertEquals("V", res.detected)
    }

    @Test
    fun recognizesO() {
        val pts = (0..60).map { i ->
            val a = (i / 60f) * 2f * PI.toFloat()
            Point(150f + cos(a) * 100f, 150f + sin(a) * 100f)
        }
        val res = GestureRecognizer.recognize(pts, target = "O")
        assertEquals("O", res.detected)
    }

    @Test
    fun recognizesW() {
        val pts = mutableListOf<Point>()
        for (i in 0..10) pts.add(Point(i * 5f, i * 18f))
        for (i in 1..10) pts.add(Point(50f + i * 5f, 180f - i * 14f))
        for (i in 1..10) pts.add(Point(100f + i * 5f, 40f + i * 14f))
        for (i in 1..10) pts.add(Point(150f + i * 5f, 180f - i * 18f))
        val res = GestureRecognizer.recognize(pts, target = "W")
        assertEquals("W", res.detected)
    }

    @Test
    fun recognizesM() {
        val pts = mutableListOf<Point>()
        for (i in 0..10) pts.add(Point(i * 5f, 200f - i * 18f))
        for (i in 1..10) pts.add(Point(50f + i * 5f, 20f + i * 14f))
        for (i in 1..10) pts.add(Point(100f + i * 5f, 160f - i * 14f))
        for (i in 1..10) pts.add(Point(150f + i * 5f, 20f + i * 18f))
        val res = GestureRecognizer.recognize(pts, target = "M")
        assertEquals("M", res.detected)
    }

    @Test
    fun rejectsStraightLineForV() {
        val line = (0..30).map { i -> Point(i * 8f, 100f) }
        val res = GestureRecognizer.recognize(line, target = "V")
        assertNull(res.detected)
    }

    @Test
    fun rejectsShortStroke() {
        val tiny = (0..5).map { i -> Point(i * 2f, i * 2f) }
        val res = GestureRecognizer.recognize(tiny, target = "V")
        assertNull(res.detected)
    }
}
