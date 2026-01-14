package com.example.notesapp.domain.repository

import androidx.lifecycle.LiveData
import com.example.notesapp.data.local.database.NoteDataBase
import com.example.notesapp.data.local.entity.Note
import com.example.notesapp.data.local.entity.Todo

class Repository(private val db: NoteDataBase) {

    fun getAllNotes() = db.getNoteDao().getAllNotes()

    suspend fun insertNote(note: Note) {
        db.getNoteDao().Insert(note)
    }

    suspend fun updateNote(note: Note) {
        db.getNoteDao().Update(note)
    }

    suspend fun deleteNote(note: Note) {
        db.getNoteDao().Delete(note)
    }

    fun getAllTodos() = db.getTodoDao().getAllTodos()

    suspend fun insertTodo(todo: Todo) {
        db.getTodoDao().insert(todo)
    }

    suspend fun updateTodo(todo: Todo) {
        db.getTodoDao().update(todo)
    }

    suspend fun deleteTodo(todo: Todo) {
        db.getTodoDao().delete(todo)
    }
}
