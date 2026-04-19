package com.example.taskmanager;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.PreferenceManager;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.taskmanager.utils.Constants;
import com.example.taskmanager.utils.NotificationHelper;
import com.example.taskmanager.worker.ReminderWorker;

import java.util.concurrent.TimeUnit;

public class TaskManagerApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Create notification channel
        NotificationHelper.createNotificationChannel(this);

        // Apply dark mode preference
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        boolean darkMode = prefs.getBoolean(Constants.PREF_DARK_MODE, false);
        AppCompatDelegate.setDefaultNightMode(
                darkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        // Schedule periodic worker for recurring tasks & overdue checks
        schedulePeriodicWorker();
    }

    private void schedulePeriodicWorker() {
        PeriodicWorkRequest reminderWork =
                new PeriodicWorkRequest.Builder(ReminderWorker.class, 6, TimeUnit.HOURS)
                        .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "reminder_worker",
                ExistingPeriodicWorkPolicy.KEEP,
                reminderWork
        );
    }
}
