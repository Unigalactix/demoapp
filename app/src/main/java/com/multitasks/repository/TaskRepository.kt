package com.multitasks.repository

import androidx.lifecycle.LiveData
import com.multitasks.database.TaskDao
import com.multitasks.model.Task
import com.multitasks.model.TaskCategory
import com.multitasks.model.TaskPriority

class TaskRepository(private val taskDao: TaskDao) {
    
    val allTasks: LiveData<List<Task>> = taskDao.getAllTasks()
    val activeTasks: LiveData<List<Task>> = taskDao.getActiveTasks()
    val completedTasks: LiveData<List<Task>> = taskDao.getCompletedTasks()
    
    fun getTasksByCategory(category: TaskCategory): LiveData<List<Task>> {
        return taskDao.getTasksByCategory(category)
    }
    
    fun getTasksByPriority(priority: TaskPriority): LiveData<List<Task>> {
        return taskDao.getTasksByPriority(priority)
    }
    
    suspend fun getTaskById(id: Long): Task? {
        return taskDao.getTaskById(id)
    }
    
    fun searchTasks(query: String): LiveData<List<Task>> {
        return taskDao.searchTasks(query)
    }
    
    suspend fun insert(task: Task): Long {
        return taskDao.insert(task)
    }
    
    suspend fun update(task: Task) {
        taskDao.update(task)
    }
    
    suspend fun delete(task: Task) {
        taskDao.delete(task)
    }
    
    suspend fun updateTaskCompletion(taskId: Long, isCompleted: Boolean) {
        taskDao.updateTaskCompletion(taskId, isCompleted)
    }
    
    suspend fun deleteCompletedTasks() {
        taskDao.deleteCompletedTasks()
    }
}
