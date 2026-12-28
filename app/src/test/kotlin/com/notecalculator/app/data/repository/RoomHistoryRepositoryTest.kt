package com.notecalculator.app.data.repository

import com.notecalculator.app.data.local.dao.CashSessionDao
import com.notecalculator.app.data.local.entity.CashSessionEntity
import com.notecalculator.app.data.local.entity.CashSessionWithEntries
import com.notecalculator.app.data.local.entity.NoteEntryEntity
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomHistoryRepositoryTest {
    @Test
    fun savesReadsUpdatesAndDeletesViaDaoTransaction() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val dao = FakeCashSessionDao()
        val repository = RoomHistoryRepository(dao = dao, ioDispatcher = dispatcher)

        assertNull(repository.getSessionById(99L))
        repository.deleteSession(99L)

        val session = CashSession(
            title = "Morning",
            createdAt = 100L,
            entries = listOf(NoteEntry(NoteDenomination.BDT_500, looseCount = 2)),
            totalNotes = 2L,
            grandTotal = 1_000L,
            targetAmount = 1_000L
        )
        val savedId = repository.saveSession(session)
        assertEquals(1L, savedId)
        assertEquals("Morning", repository.getSessionById(savedId)?.title)
        assertEquals(1, repository.observeSessions().first().size)

        repository.saveSession(
            session.copy(
                id = savedId,
                title = "Morning Revised",
                entries = listOf(NoteEntry(NoteDenomination.BDT_100, looseCount = 3)),
                totalNotes = 3L,
                grandTotal = 300L
            )
        )
        val updated = repository.getSessionById(savedId)
        assertEquals("Morning Revised", updated?.title)
        assertEquals(listOf(NoteDenomination.BDT_100), updated?.entries?.map(NoteEntry::denomination))

        repository.saveSession(
            session.copy(id = savedId, title = "Cleared", entries = emptyList(), totalNotes = 0L, grandTotal = 0L)
        )
        assertTrue(repository.getSessionById(savedId)?.entries.isNullOrEmpty())

        repository.deleteSession(savedId)
        assertNull(repository.getSessionById(savedId))
        assertEquals(0, repository.observeSessions().first().size)

        repository.saveSession(session.copy(id = 0L, title = "One"))
        repository.saveSession(session.copy(id = 0L, title = "Two"))
        assertEquals(2, repository.observeSessions().first().size)
        repository.deleteAllSessions()
        assertEquals(0, repository.observeSessions().first().size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun saveSessionRejectsNegativeId() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repository = RoomHistoryRepository(dao = FakeCashSessionDao(), ioDispatcher = dispatcher)
        repository.saveSession(
            CashSession(
                id = -1L,
                title = null,
                createdAt = 100L,
                entries = emptyList(),
                totalNotes = 0L,
                grandTotal = 0L,
                targetAmount = null
            )
        )
    }

    private class FakeCashSessionDao : CashSessionDao {
        private val store = MutableStateFlow<List<CashSessionWithEntries>>(emptyList())
        private var nextId = 1L

        override fun observeAll(): Flow<List<CashSessionWithEntries>> = store

        override suspend fun getById(id: Long): CashSessionWithEntries? = store.value.firstOrNull {
            it.session.id == id
        }

        override suspend fun upsertSession(entity: CashSessionEntity): Long {
            val isInsert = entity.id == 0L || store.value.none { it.session.id == entity.id }
            val id = if (entity.id == 0L) nextId++ else entity.id
            store.update { current ->
                val existingEntries = current.firstOrNull { it.session.id == id }?.entries.orEmpty()
                current.filterNot { it.session.id == id } +
                    CashSessionWithEntries(entity.copy(id = id), existingEntries)
            }
            return if (isInsert) id else -1L
        }

        override suspend fun insertEntries(entries: List<NoteEntryEntity>) {
            val sessionId = entries.firstOrNull()?.sessionId ?: return
            store.update { current ->
                current.map { row -> if (row.session.id == sessionId) row.copy(entries = entries) else row }
            }
        }

        override suspend fun deleteEntriesForSession(sessionId: Long) {
            store.update { current ->
                current.map { row -> if (row.session.id == sessionId) row.copy(entries = emptyList()) else row }
            }
        }

        override suspend fun deleteById(id: Long) {
            store.update { current -> current.filterNot { it.session.id == id } }
        }

        override suspend fun deleteAll() {
            store.value = emptyList()
        }
    }
}
