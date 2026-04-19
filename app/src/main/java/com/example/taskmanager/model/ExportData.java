package com.example.taskmanager.model;

import java.util.List;

/**
 * Wrapper class for exporting/importing all app data as JSON.
 */
public class ExportData {
    private List<Task> tasks;
    private List<Category> categories;
    private List<SubTask> subTasks;
    private long exportDate;
    private String appVersion;

    public ExportData() {
        this.exportDate = System.currentTimeMillis();
        this.appVersion = "1.0";
    }

    public List<Task> getTasks() { return tasks; }
    public void setTasks(List<Task> tasks) { this.tasks = tasks; }

    public List<Category> getCategories() { return categories; }
    public void setCategories(List<Category> categories) { this.categories = categories; }

    public List<SubTask> getSubTasks() { return subTasks; }
    public void setSubTasks(List<SubTask> subTasks) { this.subTasks = subTasks; }

    public long getExportDate() { return exportDate; }
    public void setExportDate(long exportDate) { this.exportDate = exportDate; }

    public String getAppVersion() { return appVersion; }
    public void setAppVersion(String appVersion) { this.appVersion = appVersion; }
}
