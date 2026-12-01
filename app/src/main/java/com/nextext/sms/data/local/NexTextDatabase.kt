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
        CategoryOverrideEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class NexTextDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
    abstract fun transactionDao(): TransactionDao
    abstract fun reminderDao(): ReminderDao
    abstract fun transitOrderDao(): TransitOrderDao
    abstract fun senderRuleDao(): SenderRuleDao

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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { instance = it }
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `messages` ADD COLUMN `isMms` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `messages` ADD COLUMN `attachmentUri` TEXT")
                db.execSQL("ALTER TABLE `messages` ADD COLUMN `attachmentMime` TEXT")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `scheduled_messages`")
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // No-op: scheduled_messages was removed in v4.
            }
        }
    }
}
