package com.example.notesapp.data.local.database


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.notesapp.data.local.dao.NoteDao
import com.example.notesapp.data.local.dao.TodoDao
import com.example.notesapp.data.local.entity.Note
import com.example.notesapp.data.local.entity.Todo

@Database(
    entities = [Note::class, Todo::class],
    version = 2,
    exportSchema = false
)
abstract class NoteDataBase : RoomDatabase() {

    abstract fun getNoteDao(): NoteDao
    abstract fun getTodoDao(): TodoDao

    companion object {
        @Volatile
        private var INSTANCE: NoteDataBase? = null

        fun getDataBase(context: Context): NoteDataBase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NoteDataBase::class.java,
                    "notes_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
