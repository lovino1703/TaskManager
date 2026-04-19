package com.example.taskmanager.utils;

public class Constants {

    // Priority levels
    public static final int PRIORITY_LOW = 0;
    public static final int PRIORITY_MEDIUM = 1;
    public static final int PRIORITY_HIGH = 2;

    // Task status
    public static final int STATUS_IN_PROGRESS = 0;
    public static final int STATUS_COMPLETED = 1;
    public static final int STATUS_OVERDUE = 2;

    // Recurring types
    public static final int RECURRING_NONE = 0;
    public static final int RECURRING_DAILY = 1;
    public static final int RECURRING_WEEKLY = 2;
    public static final int RECURRING_MONTHLY = 3;

    // Reminder options (in minutes before deadline)
    public static final int REMINDER_NONE = 0;
    public static final int REMINDER_5_MIN = 5;
    public static final int REMINDER_15_MIN = 15;
    public static final int REMINDER_30_MIN = 30;
    public static final int REMINDER_1_HOUR = 60;
    public static final int REMINDER_1_DAY = 1440;

    // Intent extras
    public static final String EXTRA_TASK_ID = "extra_task_id";
    public static final String EXTRA_TASK = "extra_task";
    public static final String EXTRA_CATEGORY_ID = "extra_category_id";
    public static final String EXTRA_IS_EDIT = "extra_is_edit";

    // Notification
    public static final String NOTIFICATION_CHANNEL_ID = "task_reminder_channel";
    public static final String NOTIFICATION_CHANNEL_NAME = "Nhắc nhở công việc";
    public static final int NOTIFICATION_BASE_ID = 1000;

    // SharedPreferences
    public static final String PREF_NAME = "task_manager_prefs";
    public static final String PREF_ONBOARDING_DONE = "onboarding_done";
    public static final String PREF_DARK_MODE = "dark_mode";
    public static final String PREF_DEFAULT_REMINDER = "default_reminder";
    public static final String PREF_SORT_BY = "sort_by";

    // Sort options
    public static final int SORT_BY_DUE_DATE = 0;
    public static final int SORT_BY_PRIORITY = 1;
    public static final int SORT_BY_CREATED = 2;
    public static final int SORT_BY_NAME = 3;

    // Export
    public static final String EXPORT_FILE_NAME = "task_manager_backup.json";
}
