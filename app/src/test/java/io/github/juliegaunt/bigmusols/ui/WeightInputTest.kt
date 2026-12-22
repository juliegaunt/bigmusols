package io.github.juliegaunt.bigmusols.ui

import io.github.juliegaunt.bigmusols.data.equipment.formatLb
import io.github.juliegaunt.bigmusols.ui.equipment.WeightError
import io.github.juliegaunt.bigmusols.ui.equipment.WeightInputException
import io.github.juliegaunt.bigmusols.ui.equipment.parseWeight
import org.junit.Assert.assertEquals
import org.junit.Test

class WeightInputTest {
    @Test
    fun `reads whole and decimal weights`() {
        assertEquals(45.0, parseWeight("45", allowZero = false).getOrThrow(), 0.0)
        assertEquals(2.5, parseWeight(" 2.5 ", allowZero = false).getOrThrow(), 0.0)
        assertEquals(2.5, parseWeight("2,5", allowZero = false).getOrThrow(), 0.0)
    }

    @Test
    fun `explains what is wrong`() {
        assertEquals(WeightError.EMPTY, error(""))
        assertEquals(WeightError.EMPTY, error("abc"))
        assertEquals(WeightError.EMPTY, error("-5"))
        assertEquals(WeightError.ZERO, error("0"))
        assertEquals(WeightError.TOO_HEAVY, error("1001"))
        assertEquals(WeightError.DUPLICATE, error("45", taken = setOf(45.0)))
    }

    @Test
    fun `zero is fine where allowed`() {
        assertEquals(0.0, parseWeight("0", allowZero = true).getOrThrow(), 0.0)
    }

    @Test
    fun `formats weights without trailing zeros`() {
        assertEquals("45", formatLb(45.0))
        assertEquals("2.5", formatLb(2.5))
        assertEquals("1.25", formatLb(1.25))
        assertEquals("0", formatLb(0.0))
    }

    private fun error(text: String, taken: Set<Double> = emptySet()) =
        (parseWeight(text, allowZero = false, taken).exceptionOrNull() as WeightInputException).error
}
