package com.multitasks

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.multitasks.database.TaskDatabase
import com.multitasks.model.Task
import com.multitasks.model.TaskCategory
import com.multitasks.model.TaskPriority
import com.multitasks.repository.TaskRepository
import com.multitasks.viewmodel.TaskViewModel
import com.multitasks.viewmodel.TaskViewModelFactory
import java.util.*

class AddTaskActivity : AppCompatActivity() {
    
    private lateinit var taskViewModel: TaskViewModel
    private lateinit var editTitle: EditText
    private lateinit var editDescription: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var spinnerPriority: Spinner
    private lateinit var buttonDueDate: Button
    private lateinit var buttonReminderTime: Button
    private lateinit var buttonSave: Button
    private lateinit var buttonCancel: Button
    
    private var selectedDueDate: Date? = null
    private var selectedReminderTime: Date? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)
        
        setupViews()
        setupSpinners()
        setupViewModel()
        setupClickListeners()
    }

    private fun setupViews() {
        editTitle = findViewById(R.id.editTaskTitle)
        editDescription = findViewById(R.id.editTaskDescription)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        spinnerPriority = findViewById(R.id.spinnerPriority)
        buttonDueDate = findViewById(R.id.buttonDueDate)
        buttonReminderTime = findViewById(R.id.buttonReminderTime)
        buttonSave = findViewById(R.id.buttonSave)
        buttonCancel = findViewById(R.id.buttonCancel)
    }

    private fun setupSpinners() {
        // Category spinner
        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            TaskCategory.values().map { it.name }
        )
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = categoryAdapter
        
        // Priority spinner
        val priorityAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            TaskPriority.values().map { it.name }
        )
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPriority.adapter = priorityAdapter
        spinnerPriority.setSelection(1) // Default to MEDIUM
    }

    private fun setupViewModel() {
        val database = TaskDatabase.getDatabase(this)
        val repository = TaskRepository(database.taskDao())
        val factory = TaskViewModelFactory(repository)
        taskViewModel = ViewModelProvider(this, factory)[TaskViewModel::class.java]
    }

    private fun setupClickListeners() {
        buttonDueDate.setOnClickListener {
            showDatePicker { date ->
                selectedDueDate = date
                buttonDueDate.text = "Due: ${android.text.format.DateFormat.getDateFormat(this).format(date)}"
            }
        }
        
        buttonReminderTime.setOnClickListener {
            showDateTimePicker { date ->
                selectedReminderTime = date
                buttonReminderTime.text = "Reminder: ${android.text.format.DateFormat.getDateFormat(this).format(date)}"
            }
        }
        
        buttonSave.setOnClickListener {
            saveTask()
        }
        
        buttonCancel.setOnClickListener {
            finish()
        }
    }

    private fun showDatePicker(onDateSelected: (Date) -> Unit) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                onDateSelected(calendar.time)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showDateTimePicker(onDateTimeSelected: (Date) -> Unit) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        calendar.set(year, month, dayOfMonth, hourOfDay, minute)
                        onDateTimeSelected(calendar.time)
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    false
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun saveTask() {
        val title = editTitle.text.toString().trim()
        if (title.isEmpty()) {
            editTitle.error = "Title is required"
            return
        }
        
        val description = editDescription.text.toString().trim()
        val category = TaskCategory.values()[spinnerCategory.selectedItemPosition]
        val priority = TaskPriority.values()[spinnerPriority.selectedItemPosition]
        
        val task = Task(
            title = title,
            description = description,
            category = category,
            priority = priority,
            dueDate = selectedDueDate,
            reminderTime = selectedReminderTime
        )
        
        taskViewModel.insert(task)
        finish()
    }
}
