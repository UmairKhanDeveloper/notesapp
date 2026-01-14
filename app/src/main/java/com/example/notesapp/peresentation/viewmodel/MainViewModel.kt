package com.example.notesapp.peresentation.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.data.local.entity.Note
import com.example.notesapp.data.local.entity.Todo
import com.example.notesapp.domain.repository.Repository
import kotlinx.coroutines.launch

class MainViewModel(private val repository: Repository) : ViewModel() {

    val allNotes = repository.getAllNotes()
    private val _selectedNotes = mutableStateListOf<Note>()
    val selectedNotes: List<Note> get() = _selectedNotes

    fun toggleNoteSelection(note: Note) {
        if (_selectedNotes.contains(note)) _selectedNotes.remove(note)
        else _selectedNotes.add(note)
    }

    fun clearNoteSelection() {
        _selectedNotes.clear()
    }

    fun deleteSelectedNotes() {
        viewModelScope.launch {
            _selectedNotes.forEach { repository.deleteNote(it) }
            _selectedNotes.clear()
        }
    }

    fun insertNote(note: Note) = viewModelScope.launch { repository.insertNote(note) }
    fun updateNote(note: Note) = viewModelScope.launch { repository.updateNote(note) }

    val allTodos = repository.getAllTodos()
    private val _selectedTodos = mutableStateListOf<Todo>()
    val selectedTodos: List<Todo> get() = _selectedTodos

    fun toggleTodoSelection(todo: Todo) {
        if (_selectedTodos.contains(todo)) _selectedTodos.remove(todo)
        else _selectedTodos.add(todo)
    }

    fun clearTodoSelection() {
        _selectedTodos.clear()
    }

    fun deleteSelectedTodos() {
        viewModelScope.launch {
            _selectedTodos.forEach { repository.deleteTodo(it) }
            _selectedTodos.clear()
        }
    }

    fun insertTodo(todo: Todo) = viewModelScope.launch { repository.insertTodo(todo) }
    fun updateTodo(todo: Todo) = viewModelScope.launch { repository.updateTodo(todo) }
}
