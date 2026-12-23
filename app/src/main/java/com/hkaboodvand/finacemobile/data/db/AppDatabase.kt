package com.hkaboodvand.finacemobile.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hkaboodvand.finacemobile.data.db.dao.AccountDao
import com.hkaboodvand.finacemobile.data.db.dao.CategoryDao
import com.hkaboodvand.finacemobile.data.db.dao.SmsDao
import com.hkaboodvand.finacemobile.data.db.dao.TransactionDao
import com.hkaboodvand.finacemobile.data.db.entity.Account
import com.hkaboodvand.finacemobile.data.db.entity.Category
import com.hkaboodvand.finacemobile.data.db.entity.SmsMapping
import com.hkaboodvand.finacemobile.data.db.entity.SmsQueue
import com.hkaboodvand.finacemobile.data.db.entity.Transaction

@Database(
    entities = [
        Account::class,
        Transaction::class,
        SmsQueue::class,
        SmsMapping::class,
        Category::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun smsDao(): SmsDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * مهاجرت از نسخه ۲ به ۳:
         * فقط جدول جدید categories رو اضافه می‌کنه.
         * بقیه داده‌ها (حساب‌ها، تراکنش‌ها، پیامک‌ها) دست‌نخورده می‌مونن.
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `categories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `isCustom` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "finance.db"
                )
                    // ─── مهاجرت‌ها ───
                    // هر بار که version رو افزایش دادی، اینجا migration جدید اضافه کن
                    .addMigrations(MIGRATION_2_3)
                    // ⚠️ این خط رو حذف کردیم تا دیتای کاربر پاک نشه
                    // .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}