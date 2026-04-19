package com.example.taskmanager.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskWithDetails;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Task task);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Task> tasks);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    @Query("DELETE FROM tasks WHERE id = :taskId")
    void deleteById(long taskId);

    @Query("DELETE FROM tasks")
    void deleteAll();

    // ===== Basic Queries =====

    @Query("SELECT * FROM tasks ORDER BY dueDate ASC")
    LiveData<List<Task>> getAllTasks();

    @Query("SELECT * FROM tasks ORDER BY dueDate ASC")
    List<Task> getAllTasksSync();

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    LiveData<Task> getTaskById(long taskId);

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    Task getTaskByIdSync(long taskId);

    // ===== Filter by Status =====

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY priority DESC, dueDate ASC")
    LiveData<List<Task>> getActiveTasks();

    @Query("SELECT * FROM tasks WHERE isCompleted = 1 ORDER BY completedAt DESC")
    LiveData<List<Task>> getCompletedTasks();

    // ===== Today's Tasks =====

    @Query("SELECT * FROM tasks WHERE dueDate >= :startOfDay AND dueDate < :endOfDay AND isCompleted = 0 ORDER BY priority DESC, dueDate ASC")
    LiveData<List<Task>> getTodayTasks(long startOfDay, long endOfDay);

    @Query("SELECT * FROM tasks WHERE dueDate >= :startOfDay AND dueDate < :endOfDay ORDER BY priority DESC, dueDate ASC")
    LiveData<List<Task>> getAllTodayTasks(long startOfDay, long endOfDay);

    // ===== Overdue Tasks =====

    @Query("SELECT * FROM tasks WHERE dueDate < :now AND isCompleted = 0 AND dueDate > 0 ORDER BY dueDate ASC")
    LiveData<List<Task>> getOverdueTasks(long now);

    // ===== Filter by Category =====

    @Query("SELECT * FROM tasks WHERE categoryId = :categoryId ORDER BY priority DESC, dueDate ASC")
    LiveData<List<Task>> getTasksByCategory(long categoryId);

    // ===== Filter by Priority =====

    @Query("SELECT * FROM tasks WHERE priority = :priority AND isCompleted = 0 ORDER BY dueDate ASC")
    LiveData<List<Task>> getTasksByPriority(int priority);

    // ===== Search =====

    @Query("SELECT * FROM tasks WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY dueDate ASC")
    LiveData<List<Task>> searchTasks(String query);

    // ===== Date Range =====

    @Query("SELECT * FROM tasks WHERE dueDate >= :startDate AND dueDate <= :endDate ORDER BY dueDate ASC")
    LiveData<List<Task>> getTasksByDateRange(long startDate, long endDate);

    @Query("SELECT * FROM tasks WHERE dueDate >= :startDate AND dueDate <= :endDate ORDER BY dueDate ASC")
    List<Task> getTasksByDateRangeSync(long startDate, long endDate);

    // ===== Statistics =====

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 1 AND completedAt >= :since")
    LiveData<Integer> getCompletedCountSince(long since);

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 0 AND dueDate > 0")
    LiveData<Integer> getPendingCount();

    @Query("SELECT COUNT(*) FROM tasks WHERE dueDate < :now AND isCompleted = 0 AND dueDate > 0")
    LiveData<Integer> getOverdueCount(long now);

    @Query("SELECT COUNT(*) FROM tasks")
    LiveData<Integer> getTotalCount();

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 1")
    int getCompletedCountSync();

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 0")
    int getPendingCountSync();

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 0 AND dueDate < :now AND dueDate > 0")
    int getOverdueCountSync(long now);

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 1 AND completedAt >= :since")
    int getCompletedCountSinceSync(long since);

    @Query("SELECT COUNT(*) FROM tasks WHERE createdAt >= :since")
    int getCreatedCountSinceSync(long since);

    // ===== With Details (JOIN) =====

    @Transaction
    @Query("SELECT * FROM tasks ORDER BY dueDate ASC")
    LiveData<List<TaskWithDetails>> getAllTasksWithDetails();

    @Transaction
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    LiveData<TaskWithDetails> getTaskWithDetails(long taskId);

    // ===== Recurring Tasks =====

    @Query("SELECT * FROM tasks WHERE recurringType > 0")
    List<Task> getRecurringTasksSync();

    // ===== Reminder queries =====

    @Query("SELECT * FROM tasks WHERE reminderTime > 0 AND reminderTime > :now AND isCompleted = 0")
    List<Task> getUpcomingRemindersSync(long now);

    // ===== Batch Status Update =====

    @Query("UPDATE tasks SET status = 2 WHERE dueDate < :now AND isCompleted = 0 AND dueDate > 0")
    void markOverdueTasks(long now);
}
