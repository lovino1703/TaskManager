package com.example.taskmanager.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.taskmanager.model.Category;
import com.example.taskmanager.model.SubTask;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskWithDetails;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.utils.DateUtils;

import java.util.Calendar;
import java.util.List;

public class TaskViewModel extends AndroidViewModel {

    private final TaskRepository repository;

    // LiveData caches
    private final LiveData<List<Task>> allTasks;
    private final LiveData<List<Task>> activeTasks;
    private final LiveData<List<Task>> completedTasks;
    private final LiveData<List<Task>> todayTasks;
    private final LiveData<List<Task>> overdueTasks;
    private final LiveData<List<Category>> allCategories;
    private final LiveData<Integer> pendingCount;
    private final LiveData<Integer> totalCount;

    public TaskViewModel(@NonNull Application application) {
        super(application);
        repository = new TaskRepository(application);

        allTasks = repository.getAllTasks();
        activeTasks = repository.getActiveTasks();
        completedTasks = repository.getCompletedTasks();
        overdueTasks = repository.getOverdueTasks();
        allCategories = repository.getAllCategories();
        pendingCount = repository.getPendingCount();
        totalCount = repository.getTotalCount();

        // Today's tasks
        long[] today = DateUtils.getTodayRange();
        todayTasks = repository.getTodayTasks(today[0], today[1]);

        // Mark overdue tasks
        repository.markOverdueTasks();
    }

    // ===== Task Operations =====

    public void insert(Task task, TaskRepository.OnTaskInsertedListener listener) {
        repository.insertTask(task, listener);
    }

    public void update(Task task) {
        repository.updateTask(task);
    }

    public void delete(Task task) {
        repository.deleteTask(task);
    }

    public void completeTask(Task task) {
        task.setCompleted(true);
        task.setStatus(1);
        task.setCompletedAt(System.currentTimeMillis());
        repository.updateTask(task);
    }

    public void uncompleteTask(Task task) {
        task.setCompleted(false);
        task.setStatus(task.isOverdue() ? 2 : 0);
        task.setCompletedAt(0);
        repository.updateTask(task);
    }

    // ===== Getters for LiveData =====

    public LiveData<List<Task>> getAllTasks() { return allTasks; }
    public LiveData<List<Task>> getActiveTasks() { return activeTasks; }
    public LiveData<List<Task>> getCompletedTasks() { return completedTasks; }
    public LiveData<List<Task>> getTodayTasks() { return todayTasks; }
    public LiveData<List<Task>> getOverdueTasks() { return overdueTasks; }
    public LiveData<List<Category>> getAllCategories() { return allCategories; }
    public LiveData<Integer> getPendingCount() { return pendingCount; }
    public LiveData<Integer> getTotalCount() { return totalCount; }

    public LiveData<Task> getTaskById(long id) {
        return repository.getTaskById(id);
    }

    public LiveData<List<Task>> searchTasks(String query) {
        return repository.searchTasks(query);
    }

    public LiveData<List<Task>> getTasksByPriority(int priority) {
        return repository.getTasksByPriority(priority);
    }

    public LiveData<List<Task>> getTasksByCategory(long categoryId) {
        return repository.getTasksByCategory(categoryId);
    }

    public LiveData<List<Task>> getTasksByDateRange(long start, long end) {
        return repository.getTasksByDateRange(start, end);
    }

    public LiveData<Integer> getOverdueCount() {
        return repository.getOverdueCount();
    }

    public LiveData<Integer> getCompletedCountSince(long since) {
        return repository.getCompletedCountSince(since);
    }

    public LiveData<List<TaskWithDetails>> getAllTasksWithDetails() {
        return repository.getAllTasksWithDetails();
    }

    // ===== Category Operations =====

    public void insertCategory(Category category) {
        repository.insertCategory(category);
    }

    public void updateCategory(Category category) {
        repository.updateCategory(category);
    }

    public void deleteCategory(Category category) {
        repository.deleteCategory(category);
    }

    public LiveData<Category> getCategoryById(long id) {
        return repository.getCategoryById(id);
    }

    public LiveData<Integer> getTaskCountForCategory(long categoryId) {
        return repository.getTaskCountForCategory(categoryId);
    }

    // ===== SubTask Operations =====

    public void insertSubTask(SubTask subTask) {
        repository.insertSubTask(subTask);
    }

    public void updateSubTask(SubTask subTask) {
        repository.updateSubTask(subTask);
    }

    public void deleteSubTask(SubTask subTask) {
        repository.deleteSubTask(subTask);
    }

    public LiveData<List<SubTask>> getSubTasksForTask(long taskId) {
        return repository.getSubTasksForTask(taskId);
    }

    // ===== Statistics Helper =====

    public TaskRepository getRepository() {
        return repository;
    }
}
