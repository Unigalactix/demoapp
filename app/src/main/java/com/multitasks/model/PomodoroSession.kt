package com.multitasks.model

data class PomodoroSession(
    val id: Long = 0,
    val taskId: Long? = null,
    val sessionType: PomodoroType = PomodoroType.WORK,
    val duration: Long = 25 * 60 * 1000, // 25 minutes in milliseconds
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long? = null,
    val isCompleted: Boolean = false,
    val isPaused: Boolean = false
)

enum class PomodoroType {
    WORK,
    SHORT_BREAK,
    LONG_BREAK
}

data class PomodoroSettings(
    val workDuration: Int = 25, // minutes
    val shortBreakDuration: Int = 5, // minutes
    val longBreakDuration: Int = 15, // minutes
    val sessionsUntilLongBreak: Int = 4
)
