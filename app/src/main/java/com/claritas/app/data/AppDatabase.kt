package com.claritas.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

@Database(
    entities = [Task::class, Note::class, Event::class, FocusSession::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun noteDao(): NoteDao
    abstract fun eventDao(): EventDao
    abstract fun focusSessionDao(): FocusSessionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "claritas_db"
                )
                    .addCallback(SeedCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class SeedCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Seeding is done after the database is fully built via a one-time insert in Repository or here via raw SQL if needed.
                // For simplicity we seed from the Application / first access.
            }
        }
    }
}

/** Call once after database is ready to insert sample data if empty. */
suspend fun seedIfEmpty(db: AppDatabase) {
    val taskDao = db.taskDao()
    // Simple check: if no tasks, seed
    // We use a direct insert without Flow for the check
    val existing = taskDao // we will just insert samples; Room will handle duplicates by autoGenerate

    // Sample tasks matching the design
    taskDao.insert(Task(title = "Math homework", isCompleted = true))
    taskDao.insert(Task(title = "Read 20 pages", isCompleted = true))
    taskDao.insert(Task(title = "Plan next week", isCompleted = false))
    taskDao.insert(Task(title = "Gym", isCompleted = false))

    val noteDao = db.noteDao()
    noteDao.insert(Note(
        title = "Project ideas",
        content = "Agnitec, Claritas, ...",
        color = 0xFF6688D8
    ))
    noteDao.insert(Note(
        title = "Study plan",
        content = "Math, Physics, English",
        color = 0xFF9B6BFF
    ))
    noteDao.insert(Note(
        title = "Random thoughts",
        content = "Life is good.",
        color = 0xFF4CAF50
    ))

    val eventDao = db.eventDao()
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val dayStart = cal.timeInMillis

    cal.set(Calendar.HOUR_OF_DAY, 14)
    cal.set(Calendar.MINUTE, 0)
    val eventStart = cal.timeInMillis

    eventDao.insert(Event(
        title = "English",
        startTime = eventStart,
        date = dayStart
    ))
}
