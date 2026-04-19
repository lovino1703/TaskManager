package com.example.taskmanager.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.taskmanager.database.AppDatabase;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.utils.NotificationHelper;

import java.util.Calendar;
import java.util.List;

/**
 * Worker that runs periodically to:
 * 1. Check for overdue tasks and update their status
 * 2. Create new instances of recurring tasks
 * 3. Reschedule upcoming reminders
 */
public class ReminderWorker extends Worker {

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        AppDatabase db = AppDatabase.getInstance(getApplicationContext());

        try {
            // 1. Mark overdue tasks
            db.taskDao().markOverdueTasks(System.currentTimeMillis());

            // 2. Handle recurring tasks
            handleRecurringTasks(db);

            // 3. Schedule upcoming reminders
            scheduleUpcomingReminders(db);

            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.retry();
        }
    }

    private void handleRecurringTasks(AppDatabase db) {
        List<Task> recurringTasks = db.taskDao().getRecurringTasksSync();

        for (Task task : recurringTasks) {
            if (task.isCompleted() && task.getRecurringType() > 0) {
                // Create a new instance of the recurring task
                Task newTask = new Task();
                newTask.setTitle(task.getTitle());
                newTask.setDescription(task.getDescription());
                newTask.setPriority(task.getPriority());
                newTask.setCategoryId(task.getCategoryId());
                newTask.setRecurringType(task.getRecurringType());
                newTask.setNotes(task.getNotes());

                // Calculate next due date
                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(task.getDueDate());

                switch (task.getRecurringType()) {
                    case 1: // Daily
                        cal.add(Calendar.DAY_OF_MONTH, 1);
                        break;
                    case 2: // Weekly
                        cal.add(Calendar.WEEK_OF_YEAR, 1);
                        break;
                    case 3: // Monthly
                        cal.add(Calendar.MONTH, 1);
                        break;
                }

                // Only create if the new due date is in the future
                if (cal.getTimeInMillis() > System.currentTimeMillis()) {
                    newTask.setDueDate(cal.getTimeInMillis());

                    // Calculate reminder time if original had one
                    if (task.getReminderTime() > 0) {
                        long reminderOffset = task.getDueDate() - task.getReminderTime();
                        newTask.setReminderTime(cal.getTimeInMillis() - reminderOffset);
                    }

                    long newId = db.taskDao().insert(newTask);

                    // Schedule reminder for new task
                    if (newTask.getReminderTime() > 0) {
                        NotificationHelper.scheduleReminder(
                                getApplicationContext(),
                                newId,
                                newTask.getTitle(),
                                newTask.getReminderTime()
                        );
                    }
                }
            }
        }
    }

    private void scheduleUpcomingReminders(AppDatabase db) {
        List<Task> tasks = db.taskDao().getUpcomingRemindersSync(System.currentTimeMillis());
        for (Task task : tasks) {
            NotificationHelper.scheduleReminder(
                    getApplicationContext(),
                    task.getId(),
                    task.getTitle(),
                    task.getReminderTime()
            );
        }
    }
}
