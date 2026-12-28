package com.notecalculator.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cash_sessions")
data class CashSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String?,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "total_notes")
    val totalNotes: Long,
    @ColumnInfo(name = "grand_total")
    val grandTotal: Long,
    @ColumnInfo(name = "target_amount")
    val targetAmount: Long?
)
