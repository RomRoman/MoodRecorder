package com.roko.moodrecorder.core.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
                ALTER TABLE RecordingEntity 
                ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT recordedAt
            """.trimIndent()
        )
    }
}