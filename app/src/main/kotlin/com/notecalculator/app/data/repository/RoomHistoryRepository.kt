package com.notecalculator.app.data.repository

import com.notecalculator.app.data.local.dao.CashSessionDao
import com.notecalculator.app.data.mapper.CashSessionMapper
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.repository.HistoryRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [HistoryRepository].
 */
class RoomHistoryRepository(private val dao: CashSessionDao, private val ioDispatcher: CoroutineDispatcher) :
    HistoryRepository {
    override fun observeSessions(): Flow<List<CashSession>> = dao.observeAll()
        .map { rows -> rows.map(CashSessionMapper::toDomain) }
        .flowOn(ioDispatcher)

    override suspend fun getSessionById(id: Long): CashSession? = withContext(ioDispatcher) {
        dao.getById(id)?.let(CashSessionMapper::toDomain)
    }

    override suspend fun saveSession(session: CashSession): Long {
        require(session.id >= 0L) { "session.id cannot be negative, got ${session.id}" }
        return withContext(ioDispatcher) {
            val record = CashSessionMapper.toRecord(session)
            dao.saveWithEntries(record.session, record.entries)
        }
    }

    override suspend fun deleteSession(id: Long) = withContext(ioDispatcher) {
        dao.deleteById(id)
    }

    override suspend fun deleteAllSessions() = withContext(ioDispatcher) {
        dao.deleteAll()
    }
}
