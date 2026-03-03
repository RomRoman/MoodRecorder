package com.roko.moodrecorder.core.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // temporary disable foreign keys, because copying table may fall
        db.execSQL("PRAGMA foreign_keys=OFF")

        // Create new table with foreign keys, because we cant add foreign keys to existing table
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS RecordTopicCrossRef_new (
                recordId INTEGER NOT NULL,
                topic TEXT NOT NULL,
                PRIMARY KEY(recordId, topic),
                FOREIGN KEY(recordId) REFERENCES RecordingEntity(recordId)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(topic) REFERENCES TopicEntity(topic)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )

        // copy data from old table to just created one
        db.execSQL(
            """
            INSERT INTO RecordTopicCrossRef_new (recordId, topic)
            SELECT recordId, topic FROM RecordTopicCrossRef
            """.trimIndent()
        )

        // Delete old table
        db.execSQL("DROP TABLE RecordTopicCrossRef")

        // Rename created table to old one
        db.execSQL("ALTER TABLE RecordTopicCrossRef_new RENAME TO RecordTopicCrossRef")

        // Create indexes for foreign keys
        db.execSQL("CREATE INDEX IF NOT EXISTS index_RecordTopicCrossRef_recordId ON RecordTopicCrossRef(recordId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_RecordTopicCrossRef_topic ON RecordTopicCrossRef(topic)")

        // Enable foreign keys again
        db.execSQL("PRAGMA foreign_keys=ON")
    }
}
 
 
 