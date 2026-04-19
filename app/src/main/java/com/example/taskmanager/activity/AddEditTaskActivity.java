package com.example.taskmanager.activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmanager.R;
import com.example.taskmanager.adapter.SubTaskAdapter;
import com.example.taskmanager.model.Category;
import com.example.taskmanager.model.SubTask;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.utils.Constants;
import com.example.taskmanager.utils.DateUtils;
import com.example.taskmanager.utils.NotificationHelper;
import com.example.taskmanager.viewmodel.TaskViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddEditTaskActivity extends AppCompatActivity implements SubTaskAdapter.OnSubTaskListener {

    private TaskViewModel viewModel;

    private TextInputEditText etTitle, etDescription, etNotes;
    private TextView tvDueDate, tvDueTime, tvReminderTime;
    private MaterialButtonToggleGroup togglePriority;
    private AutoCompleteTextView spinnerCategory, spinnerRecurring, spinnerReminder;
    private RecyclerView rvSubTasks;
    private EditText etNewSubTask;
    private MaterialButton btnAddSubTask, btnSave;
    private SubTaskAdapter subTaskAdapter;

    private boolean isEdit = false;
    private long taskId = -1;
    private Task currentTask;
    private List<Category> categoryList = new ArrayList<>();
    private Long selectedCategoryId = null;

    // Pending subtasks for new task (not yet saved to DB)
    private List<SubTask> pendingSubTasks = new ArrayList<>();

    private long selectedDueDate = 0;
    private long selectedReminderTime = 0;
    private int selectedPriority = Constants.PRIORITY_MEDIUM;
    private int selectedRecurring = Constants.RECURRING_NONE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        isEdit = getIntent().getBooleanExtra(Constants.EXTRA_IS_EDIT, false);
        taskId = getIntent().getLongExtra(Constants.EXTRA_TASK_ID, -1);

        initViews();
        setupToolbar();
        setupPriorityToggle();
        setupCategorySpinner();
        setupRecurringSpinner();
        setupReminderSpinner();
        setupDatePickers();
        setupSubTasks();

        if (isEdit && taskId != -1) {
            loadTask();
        }
    }

    private void initViews() {
        etTitle = findViewById(R.id.et_task_title);
        etDescription = findViewById(R.id.et_task_description);
        etNotes = findViewById(R.id.et_task_notes);
        tvDueDate = findViewById(R.id.tv_due_date_value);
        tvDueTime = findViewById(R.id.tv_due_time_value);
        tvReminderTime = findViewById(R.id.tv_reminder_value);
        togglePriority = findViewById(R.id.toggle_priority);
        spinnerCategory = findViewById(R.id.spinner_category);
        spinnerRecurring = findViewById(R.id.spinner_recurring);
        spinnerReminder = findViewById(R.id.spinner_reminder);
        rvSubTasks = findViewById(R.id.rv_subtasks);
        etNewSubTask = findViewById(R.id.et_new_subtask);
        btnAddSubTask = findViewById(R.id.btn_add_subtask);
        btnSave = findViewById(R.id.btn_save_task);

        btnSave.setOnClickListener(v -> saveTask());
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(isEdit ? "Chỉnh sửa công việc" : "Thêm công việc mới");
        }
    }

    private void setupPriorityToggle() {
        togglePriority.check(R.id.btn_priority_medium);

        togglePriority.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btn_priority_high) {
                selectedPriority = Constants.PRIORITY_HIGH;
            } else if (checkedId == R.id.btn_priority_medium) {
                selectedPriority = Constants.PRIORITY_MEDIUM;
            } else if (checkedId == R.id.btn_priority_low) {
                selectedPriority = Constants.PRIORITY_LOW;
            }
        });
    }

    private void setupCategorySpinner() {
        viewModel.getAllCategories().observe(this, categories -> {
            categoryList = categories;
            List<String> names = new ArrayList<>();
            names.add("Không phân loại");
            for (Category cat : categories) {
                names.add(cat.getIcon() + " " + cat.getName());
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_dropdown_item_1line, names);
            spinnerCategory.setAdapter(adapter);
        });

        spinnerCategory.setOnItemClickListener((parent, view, position, id) -> {
            if (position == 0) {
                selectedCategoryId = null;
            } else {
                selectedCategoryId = categoryList.get(position - 1).getId();
            }
        });
    }

    private void setupRecurringSpinner() {
        String[] recurringOptions = {"Không lặp", "Hàng ngày", "Hàng tuần", "Hàng tháng"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, recurringOptions);
        spinnerRecurring.setAdapter(adapter);

        spinnerRecurring.setOnItemClickListener((parent, view, position, id) -> {
            selectedRecurring = position;
        });
    }

    private void setupReminderSpinner() {
        String[] reminderOptions = {"Không nhắc", "5 phút trước", "15 phút trước", "30 phút trước", "1 giờ trước", "1 ngày trước"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, reminderOptions);
        spinnerReminder.setAdapter(adapter);

        spinnerReminder.setOnItemClickListener((parent, view, position, id) -> {
            int[] minutesBefore = {0, 5, 15, 30, 60, 1440};
            if (selectedDueDate > 0 && position > 0) {
                selectedReminderTime = selectedDueDate - (long) minutesBefore[position] * 60 * 1000;
                tvReminderTime.setText(DateUtils.formatDateTime(selectedReminderTime));
                tvReminderTime.setVisibility(View.VISIBLE);
            } else {
                selectedReminderTime = 0;
                tvReminderTime.setVisibility(View.GONE);
            }
        });
    }

    private void setupDatePickers() {
        findViewById(R.id.btn_pick_date).setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            if (selectedDueDate > 0) cal.setTimeInMillis(selectedDueDate);

            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                Calendar selected = Calendar.getInstance();
                selected.set(year, month, dayOfMonth);

                // Preserve existing time if set
                if (selectedDueDate > 0) {
                    Calendar existing = Calendar.getInstance();
                    existing.setTimeInMillis(selectedDueDate);
                    selected.set(Calendar.HOUR_OF_DAY, existing.get(Calendar.HOUR_OF_DAY));
                    selected.set(Calendar.MINUTE, existing.get(Calendar.MINUTE));
                } else {
                    selected.set(Calendar.HOUR_OF_DAY, 23);
                    selected.set(Calendar.MINUTE, 59);
                }

                selectedDueDate = selected.getTimeInMillis();
                tvDueDate.setText(DateUtils.formatDate(selectedDueDate));
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        findViewById(R.id.btn_pick_time).setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            if (selectedDueDate > 0) cal.setTimeInMillis(selectedDueDate);

            new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                Calendar selected = Calendar.getInstance();
                if (selectedDueDate > 0) {
                    selected.setTimeInMillis(selectedDueDate);
                }
                selected.set(Calendar.HOUR_OF_DAY, hourOfDay);
                selected.set(Calendar.MINUTE, minute);
                selected.set(Calendar.SECOND, 0);

                selectedDueDate = selected.getTimeInMillis();
                tvDueDate.setText(DateUtils.formatDate(selectedDueDate));
                tvDueTime.setText(DateUtils.formatTime(selectedDueDate));
                tvDueTime.setVisibility(View.VISIBLE);
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        });
    }

    private void setupSubTasks() {
        subTaskAdapter = new SubTaskAdapter(this);
        rvSubTasks.setLayoutManager(new LinearLayoutManager(this));
        rvSubTasks.setAdapter(subTaskAdapter);

        btnAddSubTask.setOnClickListener(v -> {
            String subTaskTitle = etNewSubTask.getText().toString().trim();
            if (!subTaskTitle.isEmpty()) {
                if (isEdit && taskId != -1) {
                    // Edit mode: save directly to DB
                    SubTask subTask = new SubTask(taskId, subTaskTitle);
                    viewModel.insertSubTask(subTask);
                } else {
                    // New task mode: add to pending list
                    SubTask subTask = new SubTask(0, subTaskTitle);
                    pendingSubTasks.add(subTask);
                    subTaskAdapter.submitList(new ArrayList<>(pendingSubTasks));
                }
                etNewSubTask.setText("");
            }
        });

        // Always show subtask section
        findViewById(R.id.layout_subtasks).setVisibility(View.VISIBLE);
    }

    private void loadTask() {
        viewModel.getTaskById(taskId).observe(this, task -> {
            if (task == null) return;
            currentTask = task;

            etTitle.setText(task.getTitle());
            etDescription.setText(task.getDescription());
            etNotes.setText(task.getNotes());

            // Priority
            selectedPriority = task.getPriority();
            switch (selectedPriority) {
                case Constants.PRIORITY_HIGH: togglePriority.check(R.id.btn_priority_high); break;
                case Constants.PRIORITY_LOW: togglePriority.check(R.id.btn_priority_low); break;
                default: togglePriority.check(R.id.btn_priority_medium); break;
            }

            // Due date
            selectedDueDate = task.getDueDate();
            if (selectedDueDate > 0) {
                tvDueDate.setText(DateUtils.formatDate(selectedDueDate));
                tvDueTime.setText(DateUtils.formatTime(selectedDueDate));
                tvDueTime.setVisibility(View.VISIBLE);
            }

            // Reminder
            selectedReminderTime = task.getReminderTime();
            if (selectedReminderTime > 0) {
                tvReminderTime.setText(DateUtils.formatDateTime(selectedReminderTime));
                tvReminderTime.setVisibility(View.VISIBLE);
            }

            // Category
            selectedCategoryId = task.getCategoryId();
            if (selectedCategoryId != null) {
                viewModel.getCategoryById(selectedCategoryId).observe(this, category -> {
                    if (category != null) {
                        spinnerCategory.setText(category.getIcon() + " " + category.getName(), false);
                    }
                });
            }

            // Recurring
            selectedRecurring = task.getRecurringType();
            String[] recurringOptions = {"Không lặp", "Hàng ngày", "Hàng tuần", "Hàng tháng"};
            if (selectedRecurring < recurringOptions.length) {
                spinnerRecurring.setText(recurringOptions[selectedRecurring], false);
            }

            // SubTasks
            viewModel.getSubTasksForTask(taskId).observe(this, subTasks -> {
                subTaskAdapter.submitList(subTasks);
            });
        });
    }

    private void saveTask() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String notes = etNotes.getText() != null ? etNotes.getText().toString().trim() : "";

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Vui lòng nhập tên công việc");
            etTitle.requestFocus();
            return;
        }

        Task task;
        if (isEdit && currentTask != null) {
            task = currentTask;
        } else {
            task = new Task();
        }

        task.setTitle(title);
        task.setDescription(description);
        task.setNotes(notes);
        task.setPriority(selectedPriority);
        task.setDueDate(selectedDueDate);
        task.setReminderTime(selectedReminderTime);
        task.setCategoryId(selectedCategoryId);
        task.setRecurringType(selectedRecurring);

        // Update status based on due date
        if (!task.isCompleted()) {
            task.setStatus(task.isOverdue() ? Constants.STATUS_OVERDUE : Constants.STATUS_IN_PROGRESS);
        }

        if (isEdit) {
            viewModel.update(task);

            // Reschedule notification
            if (selectedReminderTime > 0) {
                NotificationHelper.cancelReminder(this, task.getId());
                NotificationHelper.scheduleReminder(this, task.getId(), title, selectedReminderTime);
            }

            Toast.makeText(this, "Đã cập nhật công việc", Toast.LENGTH_SHORT).show();
        } else {
            viewModel.insert(task, id -> {
                // Schedule notification on background thread
                if (selectedReminderTime > 0) {
                    NotificationHelper.scheduleReminder(this, id, title, selectedReminderTime);
                }

                // Save pending subtasks with the new task ID
                for (SubTask subTask : pendingSubTasks) {
                    subTask.setTaskId(id);
                    viewModel.insertSubTask(subTask);
                }
            });
            Toast.makeText(this, "Đã thêm công việc mới", Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // === SubTask callbacks ===

    @Override
    public void onSubTaskCheckChanged(SubTask subTask, boolean isChecked) {
        subTask.setCompleted(isChecked);
        if (isEdit && taskId != -1) {
            viewModel.updateSubTask(subTask);
        } else {
            subTaskAdapter.submitList(new ArrayList<>(pendingSubTasks));
        }
    }

    @Override
    public void onSubTaskDelete(SubTask subTask) {
        if (isEdit && taskId != -1) {
            viewModel.deleteSubTask(subTask);
        } else {
            pendingSubTasks.remove(subTask);
            subTaskAdapter.submitList(new ArrayList<>(pendingSubTasks));
        }
    }
}
