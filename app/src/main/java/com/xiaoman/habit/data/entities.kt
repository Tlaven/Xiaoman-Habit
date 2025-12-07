// data/entities.kt
package com.xiaoman.habit.data

import androidx.room.*
import java.time.LocalDate

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val createDate: LocalDate = LocalDate.now()
)

@Entity(
    tableName = "checkins",
    foreignKeys = [ForeignKey(
        entity = Habit::class,
        parentColumns = ["id"],
        childColumns = ["habitId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["habitId"]), Index(value = ["date"])]
)
data class CheckIn(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val habitId: Long,
    val date: LocalDate
)

// 用于查询：一个习惯 + 它的所有打卡记录
data class HabitWithCheckIns(
    @Embedded val habit: Habit,
    @Relation(
        parentColumn = "id",
        entityColumn = "habitId"
    )
    val checkIns: List<CheckIn>
)