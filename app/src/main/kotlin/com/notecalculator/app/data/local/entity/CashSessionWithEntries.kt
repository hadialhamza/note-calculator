package com.notecalculator.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class CashSessionWithEntries(
    @Embedded
    val session: CashSessionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "session_id"
    )
    val entries: List<NoteEntryEntity>
)
