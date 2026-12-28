package com.notecalculator.app.domain.model

/**
 * Difference between the counted grand total and an optional expected target amount.
 */
sealed interface TargetVariance {
    data object None : TargetVariance

    data object ExactMatch : TargetVariance

    data class Surplus(val amount: Long) : TargetVariance {
        init {
            require(amount > 0L) { "Surplus amount must be positive, got $amount" }
        }
    }

    data class Shortage(val amount: Long) : TargetVariance {
        init {
            require(amount > 0L) { "Shortage amount must be positive, got $amount" }
        }
    }
}
