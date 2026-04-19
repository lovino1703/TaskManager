package com.example.taskmanager.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "tasks",
        foreignKeys = @ForeignKey(
                entity = Category.class,
                parentColumns = "id",
                childColumns = "categoryId",
                onDelete = ForeignKey.SET_NULL
        ),
        indices = {@Index("categoryId")}
)
public class Task implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String title;
    private String description;

    // Priority: 0 = Low (Green), 1 = Medium (Yellow), 2 = High (Red)
    private int priority;

    // Status: 0 = In Progress, 1 = Completed, 2 = Overdue
    private int status;

    private Long categoryId;

    // Timestamps in milliseconds
    private long createdAt;
    private long dueDate;
    private long reminderTime; // 0 = no reminder

    // Recurring: 0 = None, 1 = Daily, 2 = Weekly, 3 = Monthly
    private int recurringType;

    private boolean isCompleted;
    private long completedAt;

    private String notes;

    public Task() {
        this.createdAt = System.currentTimeMillis();
        this.status = 0;
        this.priority = 1;
        this.recurringType = 0;
        this.isCompleted = false;
    }

    @Ignore
    public Task(String title, String description, int priority, long dueDate, Long categoryId) {
        this();
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
        this.categoryId = categoryId;
    }

    // --- Getters & Setters ---

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getDueDate() { return dueDate; }
    public void setDueDate(long dueDate) { this.dueDate = dueDate; }

    public long getReminderTime() { return reminderTime; }
    public void setReminderTime(long reminderTime) { this.reminderTime = reminderTime; }

    public int getRecurringType() { return recurringType; }
    public void setRecurringType(int recurringType) { this.recurringType = recurringType; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public long getCompletedAt() { return completedAt; }
    public void setCompletedAt(long completedAt) { this.completedAt = completedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    // --- Helper Methods ---

    public String getPriorityText() {
        switch (priority) {
            case 2: return "Cao";
            case 1: return "Trung bình";
            case 0: return "Thấp";
            default: return "Không rõ";
        }
    }

    public String getStatusText() {
        switch (status) {
            case 0: return "Đang làm";
            case 1: return "Đã xong";
            case 2: return "Quá hạn";
            default: return "Không rõ";
        }
    }

    public String getRecurringText() {
        switch (recurringType) {
            case 1: return "Hàng ngày";
            case 2: return "Hàng tuần";
            case 3: return "Hàng tháng";
            default: return "Không lặp";
        }
    }

    public boolean isOverdue() {
        return !isCompleted && dueDate > 0 && dueDate < System.currentTimeMillis();
    }
}
