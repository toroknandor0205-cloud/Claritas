package com.claritas.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY createdAt DESC")
    fun getActiveTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND (dueDate IS NULL OR dueDate <= :endOfToday) ORDER BY createdAt DESC")
    fun getTodayTasks(endOfToday: Long): Flow<List<Task>>

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 1 AND createdAt >= :startOfDay")
    fun getCompletedTodayCount(startOfDay: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE createdAt >= :startOfDay")
    fun getTotalTodayCount(startOfDay: Long): Flow<Int>
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun getAllNotes(): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: Note): Long

    @Update
    suspend fun update(note: Note)

    @Delete
    suspend fun delete(note: Note)
}

@Dao
interface EventDao {
    @Query("SELECT * FROM events WHERE date = :dayStart ORDER BY startTime ASC")
    fun getEventsForDay(dayStart: Long): Flow<List<Event>>

    @Query("SELECT * FROM events WHERE startTime >= :from AND startTime < :to ORDER BY startTime ASC LIMIT 5")
    fun getUpcomingEvents(from: Long, to: Long): Flow<List<Event>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: Event): Long

    @Delete
    suspend fun delete(event: Event)
}

@Dao
interface FocusSessionDao {
    @Query("SELECT COUNT(*) FROM focus_sessions WHERE completedAt >= :weekStart")
    fun getSessionsThisWeek(weekStart: Long): Flow<Int>

    @Insert
    suspend fun insert(session: FocusSession)
}
