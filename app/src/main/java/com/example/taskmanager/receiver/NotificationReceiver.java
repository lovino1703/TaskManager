package com.example.taskmanager.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.taskmanager.utils.Constants;
import com.example.taskmanager.utils.NotificationHelper;

public class NotificationReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        long taskId = intent.getLongExtra(Constants.EXTRA_TASK_ID, -1);
        String taskTitle = intent.getStringExtra("task_title");

        if (taskId != -1 && taskTitle != null) {
            NotificationHelper.showNotification(
                    context,
                    taskId,
                    "⏰ Nhắc nhở công việc",
                    taskTitle + " - Đã đến lúc thực hiện!"
            );
        }
    }
}
