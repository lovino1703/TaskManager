package com.example.taskmanager.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmanager.R;
import com.example.taskmanager.activity.AddEditTaskActivity;
import com.example.taskmanager.activity.SearchActivity;
import com.example.taskmanager.adapter.TaskAdapter;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.utils.Constants;
import com.example.taskmanager.utils.DateUtils;
import com.example.taskmanager.viewmodel.TaskViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.Calendar;

public class DashboardFragment extends Fragment implements TaskAdapter.OnTaskClickListener {

    private TaskViewModel viewModel;
    private TaskAdapter taskAdapter;
    private RecyclerView recyclerView;
    private TextView tvGreeting;
    private TextView tvDate;
    private TextView tvTaskCount;
    private TextView tvEmptyState;
    private ChipGroup chipGroupFilter;
    private int currentFilter = 0; // 0=today, 1=all active, 2=completed, 3=overdue

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        initViews(view);
        setupRecyclerView();
        setupChipFilter();
        setupSwipeToDelete();
        observeData();

        // Search button
        view.findViewById(R.id.btn_search).setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), SearchActivity.class));
        });
    }

    private void initViews(View view) {
        tvGreeting = view.findViewById(R.id.tv_greeting);
        tvDate = view.findViewById(R.id.tv_date);
        tvTaskCount = view.findViewById(R.id.tv_task_count);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);
        recyclerView = view.findViewById(R.id.rv_tasks);
        chipGroupFilter = view.findViewById(R.id.chip_group_filter);

        // Set greeting based on time of day
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) {
            tvGreeting.setText("Chào buổi sáng! ☀️");
        } else if (hour < 18) {
            tvGreeting.setText("Chào buổi chiều! 🌤️");
        } else {
            tvGreeting.setText("Chào buổi tối! 🌙");
        }

        tvDate.setText(DateUtils.formatFull(System.currentTimeMillis()));
    }

    private void setupRecyclerView() {
        taskAdapter = new TaskAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(taskAdapter);
    }

    private void setupChipFilter() {
        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);

            if (checkedId == R.id.chip_today) {
                currentFilter = 0;
            } else if (checkedId == R.id.chip_all) {
                currentFilter = 1;
            } else if (checkedId == R.id.chip_completed) {
                currentFilter = 2;
            } else if (checkedId == R.id.chip_overdue) {
                currentFilter = 3;
            }
            observeData();
        });
    }

    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Task deletedTask = taskAdapter.getCurrentList().get(position);

                viewModel.delete(deletedTask);

                // Undo Snackbar
                Snackbar.make(recyclerView, "Đã xóa: " + deletedTask.getTitle(), Snackbar.LENGTH_LONG)
                        .setAction("Hoàn tác", v -> {
                            viewModel.insert(deletedTask, null);
                        })
                        .show();
            }
        };
        new ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerView);
    }

    private void observeData() {
        // Remove previous observers
        viewModel.getTodayTasks().removeObservers(getViewLifecycleOwner());
        viewModel.getActiveTasks().removeObservers(getViewLifecycleOwner());
        viewModel.getCompletedTasks().removeObservers(getViewLifecycleOwner());
        viewModel.getOverdueTasks().removeObservers(getViewLifecycleOwner());

        switch (currentFilter) {
            case 0: // Today
                viewModel.getTodayTasks().observe(getViewLifecycleOwner(), tasks -> {
                    taskAdapter.submitList(tasks);
                    updateEmptyState(tasks == null || tasks.isEmpty());
                    tvTaskCount.setText(tasks != null ? tasks.size() + " công việc hôm nay" : "0 công việc hôm nay");
                });
                break;

            case 1: // All active
                viewModel.getActiveTasks().observe(getViewLifecycleOwner(), tasks -> {
                    taskAdapter.submitList(tasks);
                    updateEmptyState(tasks == null || tasks.isEmpty());
                    tvTaskCount.setText(tasks != null ? tasks.size() + " công việc đang làm" : "0 công việc");
                });
                break;

            case 2: // Completed
                viewModel.getCompletedTasks().observe(getViewLifecycleOwner(), tasks -> {
                    taskAdapter.submitList(tasks);
                    updateEmptyState(tasks == null || tasks.isEmpty());
                    tvTaskCount.setText(tasks != null ? tasks.size() + " đã hoàn thành" : "0 đã hoàn thành");
                });
                break;

            case 3: // Overdue
                viewModel.getOverdueTasks().observe(getViewLifecycleOwner(), tasks -> {
                    taskAdapter.submitList(tasks);
                    updateEmptyState(tasks == null || tasks.isEmpty());
                    tvTaskCount.setText(tasks != null ? tasks.size() + " quá hạn" : "0 quá hạn");
                });
                break;
        }
    }

    private void updateEmptyState(boolean isEmpty) {
        tvEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

        if (isEmpty) {
            switch (currentFilter) {
                case 0: tvEmptyState.setText("Không có công việc nào hôm nay 🎉\nHãy thêm công việc mới!"); break;
                case 1: tvEmptyState.setText("Không có công việc đang làm 🎉"); break;
                case 2: tvEmptyState.setText("Chưa có công việc nào hoàn thành"); break;
                case 3: tvEmptyState.setText("Không có công việc quá hạn 👍"); break;
            }
        }
    }

    // === TaskAdapter callbacks ===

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
            Snackbar.make(recyclerView, "✅ " + task.getTitle() + " đã hoàn thành!", Snackbar.LENGTH_SHORT).show();
        } else {
            viewModel.uncompleteTask(task);
        }
    }

    @Override
    public void onTaskLongClick(Task task) {
        // Show delete confirmation
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xóa công việc")
                .setMessage("Bạn có chắc muốn xóa \"" + task.getTitle() + "\"?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    viewModel.delete(task);
                    Snackbar.make(recyclerView, "Đã xóa: " + task.getTitle(), Snackbar.LENGTH_LONG)
                            .setAction("Hoàn tác", v -> viewModel.insert(task, null))
                            .show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
