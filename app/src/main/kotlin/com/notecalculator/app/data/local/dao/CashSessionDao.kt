package com.notecalculator.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.notecalculator.app.data.local.entity.CashSessionEntity
import com.notecalculator.app.data.local.entity.CashSessionWithEntries
import com.notecalculator.app.data.local.entity.NoteEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CashSessionDao {
    @Transaction
    @Query("SELECT * FROM cash_sessions ORDER BY created_at DESC, id DESC")
    fun observeAll(): Flow<List<CashSessionWithEntries>>

    @Transaction
    @Query("SELECT * FROM cash_sessions WHERE id = :id")
    suspend fun getById(id: Long): CashSessionWithEntries?

    @Upsert
    suspend fun upsertSession(entity: CashSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<NoteEntryEntity>)

    @Query("DELETE FROM session_entries WHERE session_id = :sessionId")
    suspend fun deleteEntriesForSession(sessionId: Long)

    @Transaction
    suspend fun saveWithEntries(session: CashSessionEntity, entries: List<NoteEntryEntity>): Long {
        val result = upsertSession(session)
        val assignedId = if (result == -1L) session.id else result
        deleteEntriesForSession(assignedId)
        if (entries.isNotEmpty()) {
            insertEntries(entries.map { it.copy(sessionId = assignedId) })
        }
        return assignedId
    }

    @Query("DELETE FROM cash_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM cash_sessions")
    suspend fun deleteAll()
}
