package com.notecalculator.app.domain.repository

import com.notecalculator.app.domain.model.CashSession
import kotlinx.coroutines.flow.Flow

/**
 * Persistence contract for saved cash calculation sessions.
 */
interface HistoryRepository {
    /**
     * Emits all saved sessions ordered by `createdAt DESC, id DESC`.
     */
    fun observeSessions(): Flow<List<CashSession>>

    /**
     * Returns the session with [id], or `null` if it does not exist.
     */
    suspend fun getSessionById(id: Long): CashSession?

    /**
     * Inserts a new session when `session.id == 0L` (assigning a positive ID) or replaces
     * an existing session when `session.id > 0L`. Throws [IllegalArgumentException] for `id < 0L`.
     */
    suspend fun saveSession(session: CashSession): Long

    /**
     * Deletes the session matching [id]. Deleting a missing ID is a safe no-op.
     */
    suspend fun deleteSession(id: Long)

    /**
     * Permanently removes all saved sessions.
     */
    suspend fun deleteAllSessions()
}
