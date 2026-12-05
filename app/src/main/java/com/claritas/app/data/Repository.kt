package com.claritas.app.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class Repository(private val db: AppDatabase) {
    private val taskDao = db.taskDao()
    private val noteDao = db.noteDao()
    private val eventDao = db.eventDao()
    private val focusDao = db.focusSessionDao()

    // Tasks
    fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()
    fun getActiveTasks(): Flow<List<Task>> = taskDao.getActiveTasks()

    fun getTodayTasks(): Flow<List<Task>> {
        val end = endOfToday()
        return taskDao.getTodayTasks(end)
    }

    suspend fun addTask(title: String) {
        taskDao.insert(Task(title = title))
    }

    suspend fun toggleTask(task: Task) {
        taskDao.update(task.copy(isCompleted = !task.isCompleted))
    }

    suspend fun deleteTask(task: Task) {
        taskDao.delete(task)
    }

    fun getCompletedTodayCount(): Flow<Int> = taskDao.getCompletedTodayCount(startOfToday())
    fun getTotalTodayCount(): Flow<Int> = taskDao.getTotalTodayCount(startOfToday())

    // Notes
    fun getAllNotes(): Flow<List<Note>> = noteDao.getAllNotes()

    suspend fun addNote(title: String, content: String, color: Long = 0xFF6688D8) {
        noteDao.insert(Note(title = title, content = content, color = color))
    }

    suspend fun updateNote(note: Note) {
        noteDao.update(note.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteNote(note: Note) {
        noteDao.delete(note)
    }

    // Events
    fun getEventsForDay(dayStart: Long): Flow<List<Event>> = eventDao.getEventsForDay(dayStart)

    fun getUpcomingEvents(): Flow<List<Event>> {
        val now = System.currentTimeMillis()
        val weekLater = now + 7 * 24 * 60 * 60 * 1000L
        return eventDao.getUpcomingEvents(now, weekLater)
    }

    suspend fun addEvent(title: String, startTime: Long, dayStart: Long) {
        eventDao.insert(Event(title = title, startTime = startTime, date = dayStart))
    }

    // Focus
    fun getSessionsThisWeek(): Flow<Int> = focusDao.getSessionsThisWeek(startOfWeek())

    suspend fun recordFocusSession(minutes: Int) {
        focusDao.insert(FocusSession(durationMinutes = minutes))
    }

    // Helpers
    private fun startOfToday(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun endOfToday(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    private fun startOfWeek(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
