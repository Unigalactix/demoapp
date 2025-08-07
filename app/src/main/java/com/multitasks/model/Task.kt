package com.multitasks.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: TaskCategory = TaskCategory.GENERAL,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isCompleted: Boolean = false,
    val createdAt: Date = Date(),
    val dueDate: Date? = null,
    val reminderTime: Date? = null
)

enum class TaskCategory {
    GENERAL,
    WORK,
    PERSONAL,
    SHOPPING,
    HEALTH,
    EDUCATION,
    TRAVEL
}

enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}
