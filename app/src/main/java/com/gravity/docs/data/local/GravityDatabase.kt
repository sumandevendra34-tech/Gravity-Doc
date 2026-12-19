package com.gravity.docs.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import com.gravity.docs.data.local.dao.DocumentDao
import com.gravity.docs.data.local.entity.CommentEntity
import com.gravity.docs.data.local.entity.DocumentEntity
import com.gravity.docs.data.local.entity.DocumentTabEntity
import com.gravity.docs.data.local.entity.VersionSnapshotEntity

@Database(
    entities = [
        DocumentEntity::class,
        DocumentTabEntity::class,
        CommentEntity::class,
        VersionSnapshotEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class GravityDatabase : RoomDatabase() {
    abstract fun documentDao(): DocumentDao

    companion object {
        @Volatile
        private var INSTANCE: GravityDatabase? = null

        /**
         * Explicit Room migrations so schema upgrades preserve user documents
         * without ever dropping tables destructively.
         */
        val MIGRATIONS: Array<Migration> = arrayOf()

        fun getInstance(context: Context): GravityDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    GravityDatabase::class.java,
                    "gravity_docs.db"
                )
                    .addMigrations(*MIGRATIONS)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
