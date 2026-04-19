package com.example.taskmanager.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.taskmanager.model.SubTask;

import java.util.List;

@Dao
public interface SubTaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(SubTask subTask);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<SubTask> subTasks);

    @Update
    void update(SubTask subTask);

    @Delete
    void delete(SubTask subTask);

    @Query("DELETE FROM subtasks WHERE taskId = :taskId")
    void deleteByTaskId(long taskId);

    @Query("DELETE FROM subtasks")
    void deleteAll();

    @Query("SELECT * FROM subtasks WHERE taskId = :taskId ORDER BY sortOrder ASC")
    LiveData<List<SubTask>> getSubTasksForTask(long taskId);

    @Query("SELECT * FROM subtasks WHERE taskId = :taskId ORDER BY sortOrder ASC")
    List<SubTask> getSubTasksForTaskSync(long taskId);

    @Query("SELECT * FROM subtasks ORDER BY taskId ASC")
    List<SubTask> getAllSubTasksSync();

    @Query("SELECT COUNT(*) FROM subtasks WHERE taskId = :taskId AND isCompleted = 1")
    LiveData<Integer> getCompletedSubTaskCount(long taskId);

    @Query("SELECT COUNT(*) FROM subtasks WHERE taskId = :taskId")
    LiveData<Integer> getTotalSubTaskCount(long taskId);
}
