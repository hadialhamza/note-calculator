package com.notecalculator.app.data.mapper

import com.notecalculator.app.data.local.entity.CashSessionEntity
import com.notecalculator.app.data.local.entity.CashSessionWithEntries
import com.notecalculator.app.data.local.entity.NoteEntryEntity
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.domain.validation.InputLimits

/**
 * Pure Kotlin mapper between Room persistence entities and domain [CashSession] models.
 */
object CashSessionMapper {
    data class CashSessionRecord(val session: CashSessionEntity, val entries: List<NoteEntryEntity>)

    fun toDomain(source: CashSessionWithEntries): CashSession {
        val domainEntries = source.entries
            .mapNotNull(::toDomainEntry)
            .sortedByDescending { it.denomination.value }
        var totalNotes = 0L
        var grandTotal = 0L
        for (entry in domainEntries) {
            totalNotes = Math.addExact(totalNotes, entry.totalNotes)
            grandTotal = Math.addExact(grandTotal, entry.subtotal)
        }
        return CashSession(
            id = source.session.id,
            title = source.session.title,
            createdAt = source.session.createdAt,
            entries = domainEntries,
            totalNotes = totalNotes,
            grandTotal = grandTotal,
            targetAmount = source.session.targetAmount?.coerceAtLeast(0L)
        )
    }

    fun toRecord(domain: CashSession): CashSessionRecord {
        require(domain.entries.distinctBy(NoteEntry::denomination).size == domain.entries.size) {
            "entries must not contain duplicate denominations"
        }
        val sessionEntity = CashSessionEntity(
            id = domain.id,
            title = domain.title,
            createdAt = domain.createdAt,
            totalNotes = domain.totalNotes,
            grandTotal = domain.grandTotal,
            targetAmount = domain.targetAmount
        )
        val entryEntities = domain.entries.map { entry ->
            NoteEntryEntity(
                sessionId = domain.id,
                denomination = entry.denomination.value,
                looseCount = entry.looseCount,
                bundleCount = entry.bundleCount,
                bundleSize = entry.bundleSize
            )
        }
        return CashSessionRecord(session = sessionEntity, entries = entryEntities)
    }

    private fun toDomainEntry(entity: NoteEntryEntity): NoteEntry? {
        val denomination = NoteDenomination.fromValue(entity.denomination) ?: return null
        return NoteEntry(
            denomination = denomination,
            looseCount = entity.looseCount.coerceIn(0, InputLimits.MAX_NOTE_COUNT),
            bundleCount = entity.bundleCount.coerceIn(0, InputLimits.MAX_NOTE_COUNT),
            bundleSize = entity.bundleSize.coerceIn(InputLimits.MIN_BUNDLE_SIZE, InputLimits.MAX_BUNDLE_SIZE)
        )
    }
}
