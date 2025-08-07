package com.multitasks.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.multitasks.R
import com.multitasks.model.Task
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private val onItemClick: (Task) -> Unit,
    private val onPomodoroClick: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = getItem(position)
        holder.bind(task, onItemClick, onPomodoroClick)
    }

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleText: TextView = itemView.findViewById(R.id.textTaskTitle)
        private val descriptionText: TextView = itemView.findViewById(R.id.textTaskDescription)
        private val categoryText: TextView = itemView.findViewById(R.id.textTaskCategory)
        private val priorityText: TextView = itemView.findViewById(R.id.textTaskPriority)
        private val dueDateText: TextView = itemView.findViewById(R.id.textTaskDueDate)
        private val completedCheckbox: CheckBox = itemView.findViewById(R.id.checkboxCompleted)
        private val pomodoroButton: com.google.android.material.button.MaterialButton = itemView.findViewById(R.id.buttonPomodoro)

        fun bind(task: Task, onItemClick: (Task) -> Unit, onPomodoroClick: (Task) -> Unit) {
            titleText.text = task.title
            descriptionText.text = task.description
            categoryText.text = task.category.name
            priorityText.text = task.priority.name
            
            // Set due date
            if (task.dueDate != null) {
                val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                dueDateText.text = "Due: ${formatter.format(task.dueDate)}"
                dueDateText.visibility = View.VISIBLE
            } else {
                dueDateText.visibility = View.GONE
            }
            
            // Set completion status
            completedCheckbox.isChecked = task.isCompleted
            
            // Strike through completed tasks
            if (task.isCompleted) {
                titleText.paintFlags = titleText.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                descriptionText.paintFlags = descriptionText.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                titleText.paintFlags = titleText.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                descriptionText.paintFlags = descriptionText.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
            
            // Set priority color
            val priorityColor = when (task.priority) {
                com.multitasks.model.TaskPriority.LOW -> android.R.color.holo_green_light
                com.multitasks.model.TaskPriority.MEDIUM -> android.R.color.holo_orange_light
                com.multitasks.model.TaskPriority.HIGH -> android.R.color.holo_red_light
                com.multitasks.model.TaskPriority.URGENT -> android.R.color.holo_red_dark
            }
            priorityText.setTextColor(itemView.context.getColor(priorityColor))
            
            // Setup Pomodoro button
            pomodoroButton.setOnClickListener { onPomodoroClick(task) }
            
            itemView.setOnClickListener { onItemClick(task) }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem == newItem
        }
    }
}
