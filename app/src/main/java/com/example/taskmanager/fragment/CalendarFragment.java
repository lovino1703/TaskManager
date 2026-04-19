package com.example.taskmanager.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmanager.R;
import com.example.taskmanager.activity.AddEditTaskActivity;
import com.example.taskmanager.adapter.TaskAdapter;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.utils.Constants;
import com.example.taskmanager.utils.DateUtils;
import com.example.taskmanager.viewmodel.TaskViewModel;
import com.google.android.material.snackbar.Snackbar;

import java.util.Calendar;

public class CalendarFragment extends Fragment implements TaskAdapter.OnTaskClickListener {

    private TaskViewModel viewModel;
    private TaskAdapter taskAdapter;
    private CalendarView calendarView;
    private RecyclerView rvCalendarTasks;
    private TextView tvSelectedDate;
    private TextView tvNoTasks;

    private long selectedStartOfDay;
    private long selectedEndOfDay;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_calendar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        calendarView = view.findViewById(R.id.calendar_view);
        rvCalendarTasks = view.findViewById(R.id.rv_calendar_tasks);
        tvSelectedDate = view.findViewById(R.id.tv_selected_date);
        tvNoTasks = view.findViewById(R.id.tv_no_tasks_calendar);

        taskAdapter = new TaskAdapter(this);
        rvCalendarTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCalendarTasks.setAdapter(taskAdapter);

        // Default: today
        Calendar today = Calendar.getInstance();
        loadTasksForDate(today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));

        calendarView.setOnDateChangeListener((view1, year, month, dayOfMonth) -> {
            loadTasksForDate(year, month, dayOfMonth);
        });
    }

    private void loadTasksForDate(int year, int month, int dayOfMonth) {
        selectedStartOfDay = DateUtils.getStartOfDay(year, month, dayOfMonth);
        selectedEndOfDay = DateUtils.getEndOfDay(year, month, dayOfMonth);

        tvSelectedDate.setText(DateUtils.formatFull(selectedStartOfDay));

        // Remove previous observers
        viewModel.getTasksByDateRange(selectedStartOfDay, selectedEndOfDay)
                .observe(getViewLifecycleOwner(), tasks -> {
                    taskAdapter.submitList(tasks);
                    if (tasks == null || tasks.isEmpty()) {
                        tvNoTasks.setVisibility(View.VISIBLE);
                        rvCalendarTasks.setVisibility(View.GONE);
                    } else {
                        tvNoTasks.setVisibility(View.GONE);
                        rvCalendarTasks.setVisibility(View.VISIBLE);
                    }
                });
    }

    @Override
    public void onTaskClick(Task task) {
        Intent intent = new Intent(requireContext(), AddEditTaskActivity.class);
        intent.putExtra(Constants.EXTRA_TASK_ID, task.getId());
        intent.putExtra(Constants.EXTRA_IS_EDIT, true);
        startActivity(intent);
    }

    @Override
    public void onTaskCheckChanged(Task task, boolean isChecked) {
        if (isChecked) {
            viewModel.completeTask(task);
        } else {
            viewModel.uncompleteTask(task);
        }
    }

    @Override
    public void onTaskLongClick(Task task) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xóa công việc")
                .setMessage("Bạn có chắc muốn xóa \"" + task.getTitle() + "\"?")
                .setPositiveButton("Xóa", (dialog, which) -> viewModel.delete(task))
                .setNegativeButton("Hủy", null)
                .show();
    }
}
