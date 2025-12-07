// data/AppDatabase.kt
package com.xiaoman.habit.data

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Database(entities = [Habit::class, CheckIn::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
}

class Converters {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE

    @TypeConverter fun fromLocalDate(date: LocalDate?): String? = date?.format(formatter)
    @TypeConverter fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it, formatter) }
}

// 关键：从 version 1 → 2 的迁移，把旧的 checkedDates 字符串全部转成新表
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // 1. 创建新表
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS checkins (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                habitId INTEGER NOT NULL,
                date TEXT NOT NULL,
                FOREIGN KEY(habitId) REFERENCES habits(id) ON DELETE CASCADE
            )
        """.trimIndent())

        db.execSQL("CREATE INDEX IF NOT EXISTS index_checkins_habitId ON checkins(habitId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_checkins_date ON checkins(date)")

        // 2. 把旧的 checkedDates 字符串迁移过来
        db.execSQL("""
            INSERT INTO checkins (habitId, date)
            SELECT h.id, substr(value, 1, 10)
            FROM habits h, json_each('["' || replace(h.checkedDates, ',', '","') || '"]') 
            WHERE h.checkedDates != ''
        """.trimIndent())

        // 3. 删除旧字段
        db.execSQL("ALTER TABLE habits DROP COLUMN checkedDates")
    }
}

object DatabaseProvider {
    private var instance: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return instance ?: synchronized(this) {
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "xiaoman-db")
                .addMigrations(MIGRATION_1_2)
                .build()
                .also { instance = it }
        }
    }
}