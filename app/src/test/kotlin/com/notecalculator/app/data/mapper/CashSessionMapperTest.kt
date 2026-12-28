package com.notecalculator.app.data.mapper

import com.notecalculator.app.data.local.entity.CashSessionEntity
import com.notecalculator.app.data.local.entity.CashSessionWithEntries
import com.notecalculator.app.data.local.entity.NoteEntryEntity
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.domain.validation.InputLimits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CashSessionMapperTest {
    @Test
    fun roundTripsDomainAndEntitiesPreservingLargeTotals() {
        val domain = CashSession(
            id = 7L,
            title = "Shop Night",
            createdAt = 1_700_000_000_000L,
            entries = listOf(
                NoteEntry(NoteDenomination.BDT_1000, looseCount = 5, bundleCount = 1000, bundleSize = 1000),
                NoteEntry(NoteDenomination.BDT_200, looseCount = 2)
            ),
            totalNotes = 1_000_007L,
            grandTotal = 1_000_005_400L,
            targetAmount = 1_000_000_000L
        )
        val record = CashSessionMapper.toRecord(domain)
        val restored = CashSessionMapper.toDomain(
            CashSessionWithEntries(session = record.session, entries = record.entries.reversed())
        )
        assertEquals(domain, restored)
    }

    @Test
    fun roundTripsEmptyEntriesAndNullTarget() {
        val domain = CashSession(
            id = 3L,
            title = null,
            createdAt = 500L,
            entries = emptyList(),
            totalNotes = 0L,
            grandTotal = 0L,
            targetAmount = null
        )
        val record = CashSessionMapper.toRecord(domain)
        assertEquals(domain, CashSessionMapper.toDomain(CashSessionWithEntries(record.session, record.entries)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun toRecordRejectsDuplicateDenominations() {
        val domain = CashSession(
            id = 1L,
            title = "Dup",
            createdAt = 100L,
            entries = listOf(
                NoteEntry(NoteDenomination.BDT_500, looseCount = 1),
                NoteEntry(NoteDenomination.BDT_500, looseCount = 2)
            ),
            totalNotes = 3L,
            grandTotal = 1_500L,
            targetAmount = null
        )
        CashSessionMapper.toRecord(domain)
    }

    @Test
    fun filtersUnknownDenominationsClampsBoundsAndRecomputesAggregates() {
        val raw = CashSessionWithEntries(
            session = CashSessionEntity(
                id = 1L,
                title = null,
                createdAt = 100L,
                totalNotes = -5L,
                grandTotal = -10L,
                targetAmount = -1L
            ),
            entries = listOf(
                NoteEntryEntity(sessionId = 1L, denomination = 1, looseCount = 10, bundleCount = 0, bundleSize = 100),
                NoteEntryEntity(
                    sessionId = 1L,
                    denomination = 500,
                    looseCount = 2_000_000,
                    bundleCount = -3,
                    bundleSize = 0
                ),
                NoteEntryEntity(sessionId = 1L, denomination = 1000, looseCount = 1, bundleCount = 0, bundleSize = 5000)
            )
        )
        val mapped = CashSessionMapper.toDomain(raw)
        assertNull(mapped.title)
        assertEquals(1_000_000L, mapped.totalNotes)
        assertEquals(500_000_500L, mapped.grandTotal)
        assertEquals(0L, mapped.targetAmount)
        assertEquals(
            listOf(NoteDenomination.BDT_1000, NoteDenomination.BDT_500),
            mapped.entries.map(NoteEntry::denomination)
        )
        assertEquals(InputLimits.MAX_BUNDLE_SIZE, mapped.entries[0].bundleSize)
        assertEquals(InputLimits.MAX_NOTE_COUNT, mapped.entries[1].looseCount)
        assertEquals(0, mapped.entries[1].bundleCount)
        assertEquals(InputLimits.MIN_BUNDLE_SIZE, mapped.entries[1].bundleSize)
    }
}
