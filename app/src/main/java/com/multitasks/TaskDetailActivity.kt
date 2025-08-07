package com.multitasks

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.multitasks.database.TaskDatabase
import com.multitasks.model.Task
import com.multitasks.repository.TaskRepository
import com.multitasks.viewmodel.TaskViewModel
import com.multitasks.viewmodel.TaskViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

class TaskDetailActivity : AppCompatActivity() {
    
    private lateinit var taskViewModel: TaskViewModel
    private lateinit var textTitle: TextView
    private lateinit var textDescription: TextView
    private lateinit var textCategory: TextView
    private lateinit var textPriority: TextView
    private lateinit var textDueDate: TextView
    private lateinit var textReminderTime: TextView
    private lateinit var textCreatedAt: TextView
    private lateinit var checkboxCompleted: CheckBox
    private lateinit var buttonEdit: Button
    private lateinit var buttonDelete: Button
    
    private var currentTask: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_detail)
        
        setupViews()
        setupViewModel()
        loadTask()
    }

    private fun setupViews() {
        textTitle = findViewById(R.id.textDetailTitle)
        textDescription = findViewById(R.id.textDetailDescription)
        textCategory = findViewById(R.id.textDetailCategory)
        textPriority = findViewById(R.id.textDetailPriority)
        textDueDate = findViewById(R.id.textDetailDueDate)
        textReminderTime = findViewById(R.id.textDetailReminderTime)
        textCreatedAt = findViewById(R.id.textDetailCreatedAt)
        checkboxCompleted = findViewById(R.id.checkboxDetailCompleted)
        buttonEdit = findViewById(R.id.buttonEdit)
        buttonDelete = findViewById(R.id.buttonDelete)
        
        checkboxCompleted.setOnCheckedChangeListener { _, isChecked ->
            currentTask?.let { task ->
                taskViewModel.toggleTaskCompletion(task)
            }
        }
        
        buttonDelete.setOnClickListener {
            currentTask?.let { task ->
                taskViewModel.delete(task)
                finish()
            }
        }
    }

    private fun setupViewModel() {
        val database = TaskDatabase.getDatabase(this)
        val repository = TaskRepository(database.taskDao())
        val factory = TaskViewModelFactory(repository)
        taskViewModel = ViewModelProvider(this, factory)[TaskViewModel::class.java]
    }

    private fun loadTask() {
        val taskId = intent.getLongExtra("TASK_ID", -1)
        if (taskId != -1L) {
            taskViewModel.getTaskById(taskId)
            taskViewModel.selectedTask.observe(this) { task ->
                task?.let {
                    currentTask = it
                    displayTask(it)
                }
            }
        }
    }

    private fun displayTask(task: Task) {
        textTitle.text = task.title
        textDescription.text = task.description.ifEmpty { "No description" }
        textCategory.text = "Category: ${task.category.name}"
        textPriority.text = "Priority: ${task.priority.name}"
        
        val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val dateTimeFormatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        
        if (task.dueDate != null) {
            textDueDate.text = "Due: ${dateFormatter.format(task.dueDate)}"
            textDueDate.visibility = android.view.View.VISIBLE
        } else {
            textDueDate.visibility = android.view.View.GONE
        }
        
        if (task.reminderTime != null) {
            textReminderTime.text = "Reminder: ${dateTimeFormatter.format(task.reminderTime)}"
            textReminderTime.visibility = android.view.View.VISIBLE
        } else {
            textReminderTime.visibility = android.view.View.GONE
        }
        
        textCreatedAt.text = "Created: ${dateTimeFormatter.format(task.createdAt)}"
        checkboxCompleted.isChecked = task.isCompleted
    }
}
