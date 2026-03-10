package com.example.delighted.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.delight.Todos
import com.example.delighted.data.local.AppDb
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Suppress("UNCHECKED_CAST")
class MainViewModel(
    context: Context
) : ViewModel() {

    private val driver = AppDb.getDb(context)
    private val todoQueries = driver.todoQueries

    private val _todos = MutableStateFlow<List<Todos>>(emptyList())
    val todos = _todos.asStateFlow()

    init {
        viewModelScope.launch {
            _todos.update {
                todoQueries.allTodos().executeAsList()
            }
        }
    }

    fun createTodo(title: String, description: String) {
        viewModelScope.launch {
            todoQueries.addTodo(
                title = title,
                description = description
            )
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(context = context) as T
        }
    }
}