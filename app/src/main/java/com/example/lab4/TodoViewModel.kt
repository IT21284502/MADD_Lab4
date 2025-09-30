package com.example.lab4

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TodoViewModel(application: Application) : AndroidViewModel(application) {
    private val todoDao = AppDatabase.getDatabase(application).todoDao()
    
    val allTodos: Flow<List<Todo>> = todoDao.getAllTodos()
    
    private val _currentView = MutableLiveData<ViewType>()
    val currentView: LiveData<ViewType> = _currentView
    
    init {
        _currentView.value = ViewType.ADD_TODO
    }
    
    fun addTodo(title: String) {
        if (title.isNotBlank()) {
            viewModelScope.launch {
                val todo = Todo(title = title.trim())
                todoDao.insertTodo(todo)
            }
        }
    }
    
    fun updateTodo(todo: Todo) {
        viewModelScope.launch {
            todoDao.updateTodo(todo)
        }
    }
    
    fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            todoDao.deleteTodo(todo)
        }
    }
    
    fun switchToAddTodo() {
        _currentView.value = ViewType.ADD_TODO
    }
    
    fun switchToViewTodos() {
        _currentView.value = ViewType.VIEW_TODOS
    }
    
    enum class ViewType {
        ADD_TODO, VIEW_TODOS
    }
}
