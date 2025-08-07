package com.multitasks.viewmodel

import androidx.lifecycle.*
import kotlinx.coroutines.launch
import com.multitasks.model.Task
import com.multitasks.model.TaskCategory
import com.multitasks.model.TaskPriority
import com.multitasks.repository.TaskRepository

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {
    
    val allTasks: LiveData<List<Task>> = repository.allTasks
    val activeTasks: LiveData<List<Task>> = repository.activeTasks
    val completedTasks: LiveData<List<Task>> = repository.completedTasks
    
    private val _selectedTask = MutableLiveData<Task?>()
    val selectedTask: LiveData<Task?> = _selectedTask
    
    fun getTasksByCategory(category: TaskCategory): LiveData<List<Task>> {
        return repository.getTasksByCategory(category)
    }
    
    fun getTasksByPriority(priority: TaskPriority): LiveData<List<Task>> {
        return repository.getTasksByPriority(priority)
    }
    
    fun getTaskById(id: Long) = viewModelScope.launch {
        _selectedTask.value = repository.getTaskById(id)
    }
    
    fun searchTasks(query: String): LiveData<List<Task>> {
        return repository.searchTasks(query)
    }
    
    fun insert(task: Task) = viewModelScope.launch {
        repository.insert(task)
    }
    
    fun update(task: Task) = viewModelScope.launch {
        repository.update(task)
    }
    
    fun delete(task: Task) = viewModelScope.launch {
        repository.delete(task)
    }
    
    fun toggleTaskCompletion(task: Task) = viewModelScope.launch {
        repository.updateTaskCompletion(task.id, !task.isCompleted)
    }
    
    fun deleteCompletedTasks() = viewModelScope.launch {
        repository.deleteCompletedTasks()
    }
}

class TaskViewModelFactory(private val repository: TaskRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
