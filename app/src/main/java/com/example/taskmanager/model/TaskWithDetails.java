package com.example.taskmanager.model;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

/**
 * POJO representing a Task with its Category and SubTasks.
 * Used for Room JOIN queries.
 */
public class TaskWithDetails {

    @Embedded
    public Task task;

    @Relation(
            parentColumn = "categoryId",
            entityColumn = "id"
    )
    public Category category;

    @Relation(
            parentColumn = "id",
            entityColumn = "taskId"
    )
    public List<SubTask> subTasks;
}
