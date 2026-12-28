package com.notecalculator.app.domain.engine

import com.notecalculator.app.domain.model.TargetVariance
import org.junit.Assert.assertEquals
import org.junit.Test

class TargetVarianceCalculatorTest {
    @Test
    fun returnsNoneWhenTargetIsNull() {
        assertEquals(TargetVariance.None, TargetVarianceCalculator.calculate(grandTotal = 5_000L, targetAmount = null))
    }

    @Test
    fun returnsExactMatchWhenValuesAreEqual() {
        assertEquals(
            TargetVariance.ExactMatch,
            TargetVarianceCalculator.calculate(grandTotal = 0L, targetAmount = 0L)
        )
        assertEquals(
            TargetVariance.ExactMatch,
            TargetVarianceCalculator.calculate(grandTotal = 27_400L, targetAmount = 27_400L)
        )
    }

    @Test
    fun returnsSurplusAndShortageCorrectly() {
        assertEquals(
            TargetVariance.Surplus(600L),
            TargetVarianceCalculator.calculate(grandTotal = 28_000L, targetAmount = 27_400L)
        )
        assertEquals(
            TargetVariance.Shortage(400L),
            TargetVarianceCalculator.calculate(grandTotal = 27_000L, targetAmount = 27_400L)
        )
    }

    @Test
    fun handlesLargeLongAndMaxBoundaryWithoutOverflow() {
        assertEquals(
            TargetVariance.Surplus(888_885_111_113L),
            TargetVarianceCalculator.calculate(1_888_885_111_113L, 1_000_000_000_000L)
        )
        assertEquals(
            TargetVariance.Surplus(Long.MAX_VALUE),
            TargetVarianceCalculator.calculate(Long.MAX_VALUE, 0L)
        )
        assertEquals(
            TargetVariance.Shortage(Long.MAX_VALUE),
            TargetVarianceCalculator.calculate(0L, Long.MAX_VALUE)
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeGrandTotal() {
        TargetVarianceCalculator.calculate(-1L, 0L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeTargetAmount() {
        TargetVarianceCalculator.calculate(0L, -1L)
    }
}
