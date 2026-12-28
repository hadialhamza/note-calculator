package com.notecalculator.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "session_entries",
    primaryKeys = ["session_id", "denomination"],
    foreignKeys = [
        ForeignKey(
            entity = CashSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["session_id"])]
)
data class NoteEntryEntity(
    @ColumnInfo(name = "session_id")
    val sessionId: Long,
    val denomination: Int,
    @ColumnInfo(name = "loose_count")
    val looseCount: Int,
    @ColumnInfo(name = "bundle_count")
    val bundleCount: Int,
    @ColumnInfo(name = "bundle_size")
    val bundleSize: Int
)
