package com.notecalculator.app.domain.engine

import com.notecalculator.app.domain.model.TargetVariance

/**
 * Computes whether a counted grand total matches, exceeds, or falls short of a target amount.
 */
object TargetVarianceCalculator {
    fun calculate(grandTotal: Long, targetAmount: Long?): TargetVariance {
        require(grandTotal >= 0L) { "grandTotal cannot be negative, got $grandTotal" }
        require(targetAmount == null || targetAmount >= 0L) {
            "targetAmount cannot be negative, got $targetAmount"
        }
        return when {
            targetAmount == null -> TargetVariance.None
            grandTotal == targetAmount -> TargetVariance.ExactMatch
            grandTotal > targetAmount -> TargetVariance.Surplus(grandTotal - targetAmount)
            else -> TargetVariance.Shortage(targetAmount - grandTotal)
        }
    }
}
