package com.example.taskmanager.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.taskmanager.database.AppDatabase;
import com.example.taskmanager.database.CategoryDao;
import com.example.taskmanager.database.SubTaskDao;
import com.example.taskmanager.database.TaskDao;
import com.example.taskmanager.model.Category;
import com.example.taskmanager.model.SubTask;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskWithDetails;

import java.util.List;

public class TaskRepository {

    private final TaskDao taskDao;
    private final CategoryDao categoryDao;
    private final SubTaskDao subTaskDao;

    public TaskRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        taskDao = db.taskDao();
        categoryDao = db.categoryDao();
        subTaskDao = db.subTaskDao();
    }

    // ============== TASK OPERATIONS ==============

    public void insertTask(Task task, OnTaskInsertedListener listener) {
        AppDatabase.databaseExecutor.execute(() -> {
            long id = taskDao.insert(task);
            if (listener != null) listener.onTaskInserted(id);
        });
    }

    public void updateTask(Task task) {
        AppDatabase.databaseExecutor.execute(() -> taskDao.update(task));
    }

    public void deleteTask(Task task) {
        AppDatabase.databaseExecutor.execute(() -> taskDao.delete(task));
    }

    public void deleteTaskById(long taskId) {
        AppDatabase.databaseExecutor.execute(() -> taskDao.deleteById(taskId));
    }

    public LiveData<List<Task>> getAllTasks() {
        return taskDao.getAllTasks();
    }

    public List<Task> getAllTasksSync() {
        return taskDao.getAllTasksSync();
    }

    public LiveData<Task> getTaskById(long taskId) {
        return taskDao.getTaskById(taskId);
    }

    public LiveData<List<Task>> getActiveTasks() {
        return taskDao.getActiveTasks();
    }

    public LiveData<List<Task>> getCompletedTasks() {
        return taskDao.getCompletedTasks();
    }

    public LiveData<List<Task>> getTodayTasks(long startOfDay, long endOfDay) {
        return taskDao.getTodayTasks(startOfDay, endOfDay);
    }

    public LiveData<List<Task>> getAllTodayTasks(long startOfDay, long endOfDay) {
        return taskDao.getAllTodayTasks(startOfDay, endOfDay);
    }

    public LiveData<List<Task>> getOverdueTasks() {
        return taskDao.getOverdueTasks(System.currentTimeMillis());
    }

    public LiveData<List<Task>> getTasksByCategory(long categoryId) {
        return taskDao.getTasksByCategory(categoryId);
    }

    public LiveData<List<Task>> getTasksByPriority(int priority) {
        return taskDao.getTasksByPriority(priority);
    }

    public LiveData<List<Task>> searchTasks(String query) {
        return taskDao.searchTasks(query);
    }

    public LiveData<List<Task>> getTasksByDateRange(long start, long end) {
        return taskDao.getTasksByDateRange(start, end);
    }

    public List<Task> getTasksByDateRangeSync(long start, long end) {
        return taskDao.getTasksByDateRangeSync(start, end);
    }

    // Statistics
    public LiveData<Integer> getCompletedCountSince(long since) {
        return taskDao.getCompletedCountSince(since);
    }

    public LiveData<Integer> getPendingCount() {
        return taskDao.getPendingCount();
    }

    public LiveData<Integer> getOverdueCount() {
        return taskDao.getOverdueCount(System.currentTimeMillis());
    }

    public LiveData<Integer> getTotalCount() {
        return taskDao.getTotalCount();
    }

    public int getCompletedCountSync() {
        return taskDao.getCompletedCountSync();
    }

    public int getPendingCountSync() {
        return taskDao.getPendingCountSync();
    }

    public int getOverdueCountSync(long now) {
        return taskDao.getOverdueCountSync(now);
    }

    public int getCompletedCountSinceSync(long since) {
        return taskDao.getCompletedCountSinceSync(since);
    }

    public int getCreatedCountSinceSync(long since) {
        return taskDao.getCreatedCountSinceSync(since);
    }

    // With details
    public LiveData<List<TaskWithDetails>> getAllTasksWithDetails() {
        return taskDao.getAllTasksWithDetails();
    }

    // Mark overdue
    public void markOverdueTasks() {
        AppDatabase.databaseExecutor.execute(() ->
                taskDao.markOverdueTasks(System.currentTimeMillis()));
    }

    // Recurring
    public List<Task> getRecurringTasksSync() {
        return taskDao.getRecurringTasksSync();
    }

    // Reminders
    public List<Task> getUpcomingRemindersSync() {
        return taskDao.getUpcomingRemindersSync(System.currentTimeMillis());
    }

    // ============== CATEGORY OPERATIONS ==============

    public void insertCategory(Category category) {
        AppDatabase.databaseExecutor.execute(() -> categoryDao.insert(category));
    }

    public void updateCategory(Category category) {
        AppDatabase.databaseExecutor.execute(() -> categoryDao.update(category));
    }

    public void deleteCategory(Category category) {
        AppDatabase.databaseExecutor.execute(() -> categoryDao.delete(category));
    }

    public LiveData<List<Category>> getAllCategories() {
        return categoryDao.getAllCategories();
    }

    public List<Category> getAllCategoriesSync() {
        return categoryDao.getAllCategoriesSync();
    }

    public LiveData<Category> getCategoryById(long id) {
        return categoryDao.getCategoryById(id);
    }

    public LiveData<Integer> getTaskCountForCategory(long categoryId) {
        return categoryDao.getTaskCountForCategory(categoryId);
    }

    // ============== SUBTASK OPERATIONS ==============

    public void insertSubTask(SubTask subTask) {
        AppDatabase.databaseExecutor.execute(() -> subTaskDao.insert(subTask));
    }

    public void updateSubTask(SubTask subTask) {
        AppDatabase.databaseExecutor.execute(() -> subTaskDao.update(subTask));
    }

    public void deleteSubTask(SubTask subTask) {
        AppDatabase.databaseExecutor.execute(() -> subTaskDao.delete(subTask));
    }

    public LiveData<List<SubTask>> getSubTasksForTask(long taskId) {
        return subTaskDao.getSubTasksForTask(taskId);
    }

    public List<SubTask> getSubTasksForTaskSync(long taskId) {
        return subTaskDao.getSubTasksForTaskSync(taskId);
    }

    public List<SubTask> getAllSubTasksSync() {
        return subTaskDao.getAllSubTasksSync();
    }

    // ============== BULK OPERATIONS (Export/Import) ==============

    public void deleteAllData() {
        AppDatabase.databaseExecutor.execute(() -> {
            subTaskDao.deleteAll();
            taskDao.deleteAll();
            categoryDao.deleteAll();
        });
    }

    /**
     * Synchronous version - delete all then import in same thread to avoid race condition.
     */
    public void deleteAllDataSync() {
        subTaskDao.deleteAll();
        taskDao.deleteAll();
        categoryDao.deleteAll();
    }

    public void importData(List<Task> tasks, List<Category> categories, List<SubTask> subTasks) {
        AppDatabase.databaseExecutor.execute(() -> {
            if (categories != null) categoryDao.insertAll(categories);
            if (tasks != null) taskDao.insertAll(tasks);
            if (subTasks != null) subTaskDao.insertAll(subTasks);
        });
    }

    /**
     * Synchronous version - import data on current thread.
     */
    public void importDataSync(List<Task> tasks, List<Category> categories, List<SubTask> subTasks) {
        if (categories != null) categoryDao.insertAll(categories);
        if (tasks != null) taskDao.insertAll(tasks);
        if (subTasks != null) subTaskDao.insertAll(subTasks);
    }

    // ============== CALLBACK INTERFACE ==============

    public interface OnTaskInsertedListener {
        void onTaskInserted(long taskId);
    }
}
