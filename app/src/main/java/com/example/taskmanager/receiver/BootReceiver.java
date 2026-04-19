package com.example.taskmanager.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.taskmanager.database.AppDatabase;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.utils.NotificationHelper;

import java.util.List;

/**
 * Reschedules all pending reminders after device reboot.
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            AppDatabase.databaseExecutor.execute(() -> {
                AppDatabase db = AppDatabase.getInstance(context);
                List<Task> tasks = db.taskDao().getUpcomingRemindersSync(System.currentTimeMillis());

                for (Task task : tasks) {
                    NotificationHelper.scheduleReminder(
                            context,
                            task.getId(),
                            task.getTitle(),
                            task.getReminderTime()
                    );
                }
            });
        }
    }
}
