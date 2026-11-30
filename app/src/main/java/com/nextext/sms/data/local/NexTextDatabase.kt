package com.nextext.sms.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        MessageEntity::class,
        MessageFtsEntity::class,
        TransactionEntity::class,
        ReminderEntity::class,
        TransitOrderEntity::class,
        BlockedSenderEntity::class,
        CategoryOverrideEntity::class,
        ScheduledMessageEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class NexTextDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
    abstract fun transactionDao(): TransactionDao
    abstract fun reminderDao(): ReminderDao
    abstract fun transitOrderDao(): TransitOrderDao
    abstract fun senderRuleDao(): SenderRuleDao
    abstract fun scheduledMessageDao(): ScheduledMessageDao

    companion object {
        @Volatile
        private var instance: NexTextDatabase? = null

        fun getInstance(context: Context): NexTextDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NexTextDatabase::class.java,
                    "nextext.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
        }

        /**
         * Adds the scheduled-send queue. The column order, types and NOT NULL flags mirror what
         * Room would generate for [ScheduledMessageEntity], so the schema identity check passes.
         */
        /**
         * Adds the MMS columns. Nullable TEXT columns and a NOT NULL booleans-with-default are the
         * shapes Room itself generates, so the schema identity check stays clean without a rebuild.
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `messages` ADD COLUMN `isMms` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `messages` ADD COLUMN `attachmentUri` TEXT")
                db.execSQL("ALTER TABLE `messages` ADD COLUMN `attachmentMime` TEXT")
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `scheduled_messages` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `address` TEXT NOT NULL,
                        `body` TEXT NOT NULL,
                        `subId` INTEGER NOT NULL,
                        `sendAt` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_scheduled_messages_sendAt` " +
                        "ON `scheduled_messages` (`sendAt`)"
                )
            }
        }
    }
}
