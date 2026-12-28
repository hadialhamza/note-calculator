package com.notecalculator.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.notecalculator.app.data.local.dao.CashSessionDao
import com.notecalculator.app.data.local.entity.CashSessionEntity
import com.notecalculator.app.data.local.entity.NoteEntryEntity

@Database(
    entities = [CashSessionEntity::class, NoteEntryEntity::class],
    version = 1,
    exportSchema = true
)
abstract class NoteCalculatorDatabase : RoomDatabase() {
    abstract fun cashSessionDao(): CashSessionDao

    companion object {
        const val DATABASE_NAME = "note_calculator.db"
    }
}
