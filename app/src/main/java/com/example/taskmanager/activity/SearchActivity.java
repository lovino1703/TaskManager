package com.example.taskmanager.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmanager.R;
import com.example.taskmanager.adapter.TaskAdapter;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.utils.Constants;
import com.example.taskmanager.viewmodel.TaskViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class SearchActivity extends AppCompatActivity implements TaskAdapter.OnTaskClickListener {

    private TaskViewModel viewModel;
    private TaskAdapter adapter;
    private EditText etSearch;
    private ChipGroup chipGroupPriority;
    private RecyclerView recyclerView;
    private TextView tvNoResults;

    private LiveData<List<Task>> currentResults;
    private int filterPriority = -1; // -1 = all

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Tìm kiếm");
        }

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        etSearch = findViewById(R.id.et_search);
        chipGroupPriority = findViewById(R.id.chip_group_search_priority);
        recyclerView = findViewById(R.id.rv_search_results);
        tvNoResults = findViewById(R.id.tv_no_results);

        adapter = new TaskAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        setupSearch();
        setupPriorityFilter();

        // Focus search
        etSearch.requestFocus();
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupPriorityFilter() {
        chipGroupPriority.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                filterPriority = -1;
            } else {
                int checkedId = checkedIds.get(0);
                if (checkedId == R.id.chip_filter_high) {
                    filterPriority = Constants.PRIORITY_HIGH;
                } else if (checkedId == R.id.chip_filter_medium) {
                    filterPriority = Constants.PRIORITY_MEDIUM;
                } else if (checkedId == R.id.chip_filter_low) {
                    filterPriority = Constants.PRIORITY_LOW;
                }
            }
            performSearch(etSearch.getText().toString().trim());
        });
    }

    private void performSearch(String query) {
        // Remove previous observer
        if (currentResults != null) {
            currentResults.removeObservers(this);
        }

        if (filterPriority >= 0 && query.isEmpty()) {
            currentResults = viewModel.getTasksByPriority(filterPriority);
        } else if (!query.isEmpty()) {
            currentResults = viewModel.searchTasks(query);
        } else {
            currentResults = viewModel.getAllTasks();
        }

        currentResults.observe(this, tasks -> {
            // Apply priority filter on results if both search and priority are active
            if (filterPriority >= 0 && !query.isEmpty()) {
                List<Task> filtered = new java.util.ArrayList<>();
                for (Task t : tasks) {
                    if (t.getPriority() == filterPriority) filtered.add(t);
                }
                adapter.submitList(filtered);
                updateEmptyState(filtered.isEmpty());
            } else {
                adapter.submitList(tasks);
                updateEmptyState(tasks == null || tasks.isEmpty());
            }
        });
    }

    private void updateEmptyState(boolean isEmpty) {
        tvNoResults.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onTaskClick(Task task) {
        Intent intent = new Intent(this, AddEditTaskActivity.class);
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
        viewModel.delete(task);
        Snackbar.make(recyclerView, "Đã xóa: " + task.getTitle(), Snackbar.LENGTH_LONG)
                .setAction("Hoàn tác", v -> viewModel.insert(task, null))
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
