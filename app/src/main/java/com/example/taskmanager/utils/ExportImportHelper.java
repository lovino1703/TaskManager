package com.example.taskmanager.utils;

import android.content.Context;
import android.net.Uri;
import android.widget.Toast;

import com.example.taskmanager.model.ExportData;
import com.example.taskmanager.repository.TaskRepository;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;

public class ExportImportHelper {

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Export all data to a JSON file via Uri (from SAF / Document picker).
     */
    public static void exportData(Context context, Uri uri, TaskRepository repository) {
        try {
            ExportData exportData = new ExportData();
            exportData.setTasks(repository.getAllTasksSync());
            exportData.setCategories(repository.getAllCategoriesSync());
            exportData.setSubTasks(repository.getAllSubTasksSync());

            String json = gson.toJson(exportData);

            OutputStream os = context.getContentResolver().openOutputStream(uri);
            if (os != null) {
                os.write(json.getBytes());
                os.close();
                showToast(context, "Xuất dữ liệu thành công!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showToast(context, "Lỗi khi xuất dữ liệu: " + e.getMessage());
        }
    }

    /**
     * Import data from a JSON file via Uri.
     */
    public static void importData(Context context, Uri uri, TaskRepository repository) {
        try {
            InputStream is = context.getContentResolver().openInputStream(uri);
            if (is != null) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();

                ExportData importedData = gson.fromJson(sb.toString(), ExportData.class);

                if (importedData != null) {
                    // IMPORTANT: delete + import must run in same thread to avoid race condition
                    repository.deleteAllDataSync();
                    repository.importDataSync(
                            importedData.getTasks(),
                            importedData.getCategories(),
                            importedData.getSubTasks()
                    );

                    showToast(context, "Nhập dữ liệu thành công! Vui lòng khởi động lại app.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showToast(context, "Lỗi khi nhập dữ liệu: " + e.getMessage());
        }
    }

    private static void showToast(Context context, String message) {
        android.os.Handler handler = new android.os.Handler(context.getMainLooper());
        handler.post(() -> Toast.makeText(context, message, Toast.LENGTH_LONG).show());
    }
}
