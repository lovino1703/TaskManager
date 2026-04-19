package com.example.taskmanager.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmanager.R;
import com.example.taskmanager.adapter.CategoryAdapter;
import com.example.taskmanager.model.Category;
import com.example.taskmanager.viewmodel.TaskViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class CategoryManagerActivity extends AppCompatActivity implements CategoryAdapter.OnCategoryClickListener {

    private TaskViewModel viewModel;
    private CategoryAdapter adapter;

    // Predefined colors for categories
    private final String[] colorOptions = {
            "#F44336", "#E91E63", "#9C27B0", "#673AB7",
            "#3F51B5", "#2196F3", "#03A9F4", "#00BCD4",
            "#009688", "#4CAF50", "#8BC34A", "#FF9800"
    };

    private final String[] colorNames = {
            "Đỏ", "Hồng", "Tím", "Tím đậm",
            "Xanh dương đậm", "Xanh dương", "Xanh nhạt", "Cyan",
            "Teal", "Xanh lá", "Xanh lá nhạt", "Cam"
    };

    private final String[] iconOptions = {
            "📚", "🏠", "💼", "👤", "❤️", "🛒",
            "🎮", "🎵", "✈️", "🍳", "⚽", "📱",
            "🎨", "📝", "🔧", "💡", "🌟", "🎯"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_manager);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Quản lý danh mục");
        }

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        RecyclerView recyclerView = findViewById(R.id.rv_categories);
        adapter = new CategoryAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        viewModel.getAllCategories().observe(this, categories -> {
            adapter.submitList(categories);
        });

        FloatingActionButton fabAdd = findViewById(R.id.fab_add_category);
        fabAdd.setOnClickListener(v -> showAddCategoryDialog());
    }

    private void showAddCategoryDialog() {
        showCategoryDialog(null);
    }

    private void showCategoryDialog(Category existingCategory) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_category, null);
        EditText etName = dialogView.findViewById(R.id.et_category_name);

        final int[] selectedColorIndex = {0};
        final int[] selectedIconIndex = {0};

        if (existingCategory != null) {
            etName.setText(existingCategory.getName());
            // Find existing color index
            for (int i = 0; i < colorOptions.length; i++) {
                if (colorOptions[i].equals(existingCategory.getColorHex())) {
                    selectedColorIndex[0] = i;
                    break;
                }
            }
        }

        String title = existingCategory != null ? "Chỉnh sửa danh mục" : "Thêm danh mục mới";

        new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập tên danh mục", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (existingCategory != null) {
                        existingCategory.setName(name);
                        viewModel.updateCategory(existingCategory);
                        Toast.makeText(this, "Đã cập nhật danh mục", Toast.LENGTH_SHORT).show();
                    } else {
                        Category category = new Category(name,
                                colorOptions[selectedColorIndex[0]],
                                iconOptions[selectedIconIndex[0]]);
                        viewModel.insertCategory(category);
                        Toast.makeText(this, "Đã thêm danh mục mới", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .setNeutralButton("Chọn màu", (dialog, which) -> {
                    // Show color picker
                    showColorPicker(etName.getText().toString().trim(), existingCategory, selectedIconIndex[0]);
                })
                .show();
    }

    private void showColorPicker(String name, Category existingCategory, int iconIndex) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Chọn màu")
                .setItems(colorNames, (dialog, which) -> {
                    showIconPicker(name, existingCategory, which);
                })
                .show();
    }

    private void showIconPicker(String name, Category existingCategory, int colorIndex) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Chọn biểu tượng")
                .setItems(iconOptions, (dialog, which) -> {
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập tên danh mục", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (existingCategory != null) {
                        existingCategory.setName(name);
                        existingCategory.setColorHex(colorOptions[colorIndex]);
                        existingCategory.setIcon(iconOptions[which]);
                        viewModel.updateCategory(existingCategory);
                    } else {
                        Category category = new Category(name, colorOptions[colorIndex], iconOptions[which]);
                        viewModel.insertCategory(category);
                    }
                    Toast.makeText(this, "Đã lưu danh mục", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    @Override
    public void onCategoryClick(Category category) {
        // Could navigate to filtered task list
    }

    @Override
    public void onCategoryEdit(Category category) {
        showCategoryDialog(category);
    }

    @Override
    public void onCategoryDelete(Category category) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Xóa danh mục")
                .setMessage("Bạn có chắc muốn xóa danh mục \"" + category.getName() + "\"?\nCác công việc thuộc danh mục này sẽ không bị xóa.")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    viewModel.deleteCategory(category);
                    Toast.makeText(this, "Đã xóa danh mục", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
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
