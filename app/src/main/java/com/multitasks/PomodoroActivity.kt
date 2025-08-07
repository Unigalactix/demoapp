package com.multitasks

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.multitasks.database.TaskDatabase
import com.multitasks.model.PomodoroType
import com.multitasks.model.Task
import com.multitasks.repository.TaskRepository
import com.multitasks.viewmodel.TaskViewModel
import com.multitasks.viewmodel.TaskViewModelFactory

class PomodoroActivity : AppCompatActivity() {
    
    private lateinit var taskViewModel: TaskViewModel
    private lateinit var progressIndicator: CircularProgressIndicator
    private lateinit var timerText: TextView
    private lateinit var sessionTypeText: TextView
    private lateinit var taskTitleText: TextView
    private lateinit var buttonPlayPause: MaterialButton
    private lateinit var buttonStop: MaterialButton
    private lateinit var buttonSkip: MaterialButton
    private lateinit var buttonSettings: MaterialButton
    private lateinit var sessionsCompletedText: TextView
    
    private var countDownTimer: CountDownTimer? = null
    private var timeLeftInMillis: Long = 25 * 60 * 1000 // 25 minutes
    private var totalTimeInMillis: Long = 25 * 60 * 1000
    private var isTimerRunning = false
    private var currentPomodoroType = PomodoroType.WORK
    private var sessionsCompleted = 0
    private var currentTask: Task? = null
    
    // Pomodoro settings
    private var workDuration = 25 * 60 * 1000L // 25 minutes
    private var shortBreakDuration = 5 * 60 * 1000L // 5 minutes
    private var longBreakDuration = 15 * 60 * 1000L // 15 minutes
    private val sessionsUntilLongBreak = 4

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pomodoro)
        
        setupViews()
        setupViewModel()
        loadTaskIfProvided()
        updateUI()
    }

    private fun setupViews() {
        progressIndicator = findViewById(R.id.progressIndicator)
        timerText = findViewById(R.id.textTimer)
        sessionTypeText = findViewById(R.id.textSessionType)
        taskTitleText = findViewById(R.id.textTaskTitle)
        buttonPlayPause = findViewById(R.id.buttonPlayPause)
        buttonStop = findViewById(R.id.buttonStop)
        buttonSkip = findViewById(R.id.buttonSkip)
        buttonSettings = findViewById(R.id.buttonSettings)
        sessionsCompletedText = findViewById(R.id.textSessionsCompleted)
        
        buttonPlayPause.setOnClickListener {
            if (isTimerRunning) {
                pauseTimer()
            } else {
                startTimer()
            }
        }
        
        buttonStop.setOnClickListener {
            stopTimer()
        }
        
        buttonSkip.setOnClickListener {
            skipSession()
        }
        
        buttonSettings.setOnClickListener {
            showSettingsDialog()
        }
    }

    private fun setupViewModel() {
        val database = TaskDatabase.getDatabase(this)
        val repository = TaskRepository(database.taskDao())
        val factory = TaskViewModelFactory(repository)
        taskViewModel = ViewModelProvider(this, factory)[TaskViewModel::class.java]
    }

    private fun loadTaskIfProvided() {
        val taskId = intent.getLongExtra("TASK_ID", -1)
        if (taskId != -1L) {
            taskViewModel.getTaskById(taskId)
            taskViewModel.selectedTask.observe(this) { task ->
                currentTask = task
                taskTitleText.text = task?.title ?: "Focus Session"
            }
        } else {
            taskTitleText.text = "Focus Session"
        }
    }

    private fun startTimer() {
        countDownTimer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateTimerText()
                updateProgress()
            }

            override fun onFinish() {
                onTimerComplete()
            }
        }.start()
        
        isTimerRunning = true
        buttonPlayPause.text = "Pause"
        buttonPlayPause.setIconResource(android.R.drawable.ic_media_pause)
    }

    private fun pauseTimer() {
        countDownTimer?.cancel()
        isTimerRunning = false
        buttonPlayPause.text = "Resume"
        buttonPlayPause.setIconResource(android.R.drawable.ic_media_play)
    }

    private fun stopTimer() {
        countDownTimer?.cancel()
        isTimerRunning = false
        resetToWorkSession()
        updateUI()
    }

    private fun skipSession() {
        countDownTimer?.cancel()
        isTimerRunning = false
        moveToNextSession()
    }

    private fun onTimerComplete() {
        isTimerRunning = false
        
        // Vibrate and show notification
        vibrate()
        
        if (currentPomodoroType == PomodoroType.WORK) {
            sessionsCompleted++
            updateSessionsCompletedText()
        }
        
        moveToNextSession()
        showSessionCompleteDialog()
    }

    private fun moveToNextSession() {
        when (currentPomodoroType) {
            PomodoroType.WORK -> {
                currentPomodoroType = if (sessionsCompleted % sessionsUntilLongBreak == 0) {
                    PomodoroType.LONG_BREAK
                } else {
                    PomodoroType.SHORT_BREAK
                }
            }
            PomodoroType.SHORT_BREAK, PomodoroType.LONG_BREAK -> {
                currentPomodoroType = PomodoroType.WORK
            }
        }
        
        setupSessionDuration()
        updateUI()
    }

    private fun setupSessionDuration() {
        when (currentPomodoroType) {
            PomodoroType.WORK -> {
                timeLeftInMillis = workDuration
                totalTimeInMillis = workDuration
            }
            PomodoroType.SHORT_BREAK -> {
                timeLeftInMillis = shortBreakDuration
                totalTimeInMillis = shortBreakDuration
            }
            PomodoroType.LONG_BREAK -> {
                timeLeftInMillis = longBreakDuration
                totalTimeInMillis = longBreakDuration
            }
        }
    }

    private fun resetToWorkSession() {
        currentPomodoroType = PomodoroType.WORK
        setupSessionDuration()
        buttonPlayPause.text = "Start"
        buttonPlayPause.setIconResource(android.R.drawable.ic_media_play)
    }

    private fun updateUI() {
        updateTimerText()
        updateProgress()
        updateSessionTypeText()
        updateSessionsCompletedText()
    }

    private fun updateTimerText() {
        val minutes = (timeLeftInMillis / 1000) / 60
        val seconds = (timeLeftInMillis / 1000) % 60
        timerText.text = String.format("%02d:%02d", minutes, seconds)
    }

    private fun updateProgress() {
        val progress = ((totalTimeInMillis - timeLeftInMillis).toFloat() / totalTimeInMillis.toFloat()) * 100
        progressIndicator.progress = progress.toInt()
    }

    private fun updateSessionTypeText() {
        sessionTypeText.text = when (currentPomodoroType) {
            PomodoroType.WORK -> "Work Session"
            PomodoroType.SHORT_BREAK -> "Short Break"
            PomodoroType.LONG_BREAK -> "Long Break"
        }
        
        // Change colors based on session type
        val color = when (currentPomodoroType) {
            PomodoroType.WORK -> getColor(R.color.pomodoro_work)
            PomodoroType.SHORT_BREAK -> getColor(R.color.pomodoro_short_break)
            PomodoroType.LONG_BREAK -> getColor(R.color.pomodoro_long_break)
        }
        progressIndicator.setIndicatorColor(color)
    }

    private fun updateSessionsCompletedText() {
        sessionsCompletedText.text = "Sessions completed: $sessionsCompleted"
    }

    private fun showSessionCompleteDialog() {
        val message = when (currentPomodoroType) {
            PomodoroType.SHORT_BREAK -> "Work session complete! Time for a short break."
            PomodoroType.LONG_BREAK -> "Great job! You've earned a long break."
            PomodoroType.WORK -> "Break's over! Ready to get back to work?"
        }
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Session Complete")
            .setMessage(message)
            .setPositiveButton("Start Next") { _, _ ->
                startTimer()
            }
            .setNegativeButton("Skip") { _, _ ->
                // Do nothing, stay paused
            }
            .show()
    }

    private fun showSettingsDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_pomodoro_settings, null)
        val workDurationPicker = dialogView.findViewById<NumberPicker>(R.id.workDurationPicker)
        val shortBreakPicker = dialogView.findViewById<NumberPicker>(R.id.shortBreakPicker)
        val longBreakPicker = dialogView.findViewById<NumberPicker>(R.id.longBreakPicker)
        
        // Setup number pickers
        workDurationPicker.minValue = 1
        workDurationPicker.maxValue = 60
        workDurationPicker.value = (workDuration / (60 * 1000)).toInt()
        
        shortBreakPicker.minValue = 1
        shortBreakPicker.maxValue = 30
        shortBreakPicker.value = (shortBreakDuration / (60 * 1000)).toInt()
        
        longBreakPicker.minValue = 1
        longBreakPicker.maxValue = 60
        longBreakPicker.value = (longBreakDuration / (60 * 1000)).toInt()
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Pomodoro Settings")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                workDuration = workDurationPicker.value * 60 * 1000L
                shortBreakDuration = shortBreakPicker.value * 60 * 1000L
                longBreakDuration = longBreakPicker.value * 60 * 1000L
                
                if (!isTimerRunning) {
                    setupSessionDuration()
                    updateUI()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun vibrate() {
        val vibrator = getSystemService(VIBRATOR_SERVICE) as android.os.Vibrator
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator.vibrate(android.os.VibrationEffect.createOneShot(1000, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(1000)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }

    override fun onBackPressed() {
        if (isTimerRunning) {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Timer Running")
                .setMessage("The timer is still running. Do you want to stop it and go back?")
                .setPositiveButton("Stop & Exit") { _, _ ->
                    stopTimer()
                    super.onBackPressed()
                }
                .setNegativeButton("Continue Timer", null)
                .show()
        } else {
            super.onBackPressed()
        }
    }
}
