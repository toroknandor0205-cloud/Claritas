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
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    seedData(database)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedData(db: AppDatabase) {
            val taskDao = db.taskDao()
            val noteDao = db.noteDao()
            val eventDao = db.eventDao()

            // Sample tasks matching the design
            taskDao.insert(Task(title = "Math homework", isCompleted = true))
            taskDao.insert(Task(title = "Read 20 pages", isCompleted = true))
            taskDao.insert(Task(title = "Plan next week", isCompleted = false))
            taskDao.insert(Task(title = "Gym", isCompleted = false))

            // Sample notes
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

            // Sample event for today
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
    }
}
