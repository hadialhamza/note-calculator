package com.notecalculator.app.fakes

import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Thread-safe in-memory [HistoryRepository] fake for pure JVM unit tests.
 */
class FakeHistoryRepository(initialSessions: List<CashSession> = emptyList()) : HistoryRepository {
    private val lock = Any()
    private val sessionsFlow: MutableStateFlow<List<CashSession>>
    private var nextId: Long

    init {
        require(initialSessions.all { it.id > 0L }) { "initialSessions must have positive IDs" }
        require(initialSessions.distinctBy(CashSession::id).size == initialSessions.size) {
            "initialSessions must not contain duplicate IDs"
        }
        sessionsFlow = MutableStateFlow(initialSessions.sortedWith(sessionOrder))
        val maxId = initialSessions.maxOfOrNull(CashSession::id) ?: 0L
        nextId = if (maxId == Long.MAX_VALUE) Long.MAX_VALUE else maxId + 1L
    }

    override fun observeSessions(): Flow<List<CashSession>> = sessionsFlow.asStateFlow()

    override suspend fun getSessionById(id: Long): CashSession? =
        synchronized(lock) { sessionsFlow.value.firstOrNull { it.id == id } }

    override suspend fun saveSession(session: CashSession): Long {
        require(session.id >= 0L) { "session.id cannot be negative, got ${session.id}" }
        return synchronized(lock) {
            val assignedId = if (session.id == 0L) {
                val id = nextId
                if (nextId < Long.MAX_VALUE) nextId++
                id
            } else {
                session.id
            }
            val saved = session.copy(id = assignedId)
            sessionsFlow.value = (sessionsFlow.value.filterNot { it.id == assignedId } + saved)
                .sortedWith(sessionOrder)
            if (assignedId >= nextId && assignedId < Long.MAX_VALUE) {
                nextId = assignedId + 1L
            }
            assignedId
        }
    }

    override suspend fun deleteSession(id: Long) {
        synchronized(lock) {
            sessionsFlow.value = sessionsFlow.value.filterNot { it.id == id }
        }
    }

    override suspend fun deleteAllSessions() {
        synchronized(lock) {
            sessionsFlow.value = emptyList()
        }
    }

    private companion object {
        val sessionOrder: Comparator<CashSession> =
            compareByDescending<CashSession> { it.createdAt }.thenByDescending { it.id }
    }
}
