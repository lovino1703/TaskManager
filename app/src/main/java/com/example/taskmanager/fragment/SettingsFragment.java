package com.example.taskmanager.fragment;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;

import com.example.taskmanager.R;
import com.example.taskmanager.activity.CategoryManagerActivity;
import com.example.taskmanager.database.AppDatabase;
import com.example.taskmanager.utils.Constants;
import com.example.taskmanager.utils.ExportImportHelper;
import com.example.taskmanager.viewmodel.TaskViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsFragment extends Fragment {

    private TaskViewModel viewModel;
    private SwitchMaterial switchDarkMode;
    private SharedPreferences prefs;

    // File picker launchers
    private final ActivityResultLauncher<Intent> exportLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        AppDatabase.databaseExecutor.execute(() ->
                                ExportImportHelper.exportData(requireContext(), uri, viewModel.getRepository()));
                    }
                }
            });

    private final ActivityResultLauncher<Intent> importLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        AppDatabase.databaseExecutor.execute(() ->
                                ExportImportHelper.importData(requireContext(), uri, viewModel.getRepository()));
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);
        prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());

        initViews(view);
    }

    private void initViews(View view) {
        switchDarkMode = view.findViewById(R.id.switch_dark_mode);

        // Dark mode
        switchDarkMode.setChecked(prefs.getBoolean(Constants.PREF_DARK_MODE, false));
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(Constants.PREF_DARK_MODE, isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        // Category management
        view.findViewById(R.id.btn_manage_categories).setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), CategoryManagerActivity.class));
        });

        // Export data
        view.findViewById(R.id.btn_export_data).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, Constants.EXPORT_FILE_NAME);
            exportLauncher.launch(intent);
        });

        // Import data
        view.findViewById(R.id.btn_import_data).setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Nhập dữ liệu")
                    .setMessage("Dữ liệu hiện tại sẽ bị thay thế bởi dữ liệu từ file backup. Bạn có chắc chắn?")
                    .setPositiveButton("Nhập", (dialog, which) -> {
                        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        intent.addCategory(Intent.CATEGORY_OPENABLE);
                        intent.setType("application/json");
                        importLauncher.launch(intent);
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        // Default reminder setting
        view.findViewById(R.id.btn_default_reminder).setOnClickListener(v -> {
            String[] options = {"Không nhắc", "5 phút trước", "15 phút trước", "30 phút trước", "1 giờ trước", "1 ngày trước"};
            int[] values = {0, 5, 15, 30, 60, 1440};
            int current = prefs.getInt(Constants.PREF_DEFAULT_REMINDER, 0);
            int selectedIndex = 0;
            for (int i = 0; i < values.length; i++) {
                if (values[i] == current) { selectedIndex = i; break; }
            }

            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Nhắc nhở mặc định")
                    .setSingleChoiceItems(options, selectedIndex, (dialog, which) -> {
                        prefs.edit().putInt(Constants.PREF_DEFAULT_REMINDER, values[which]).apply();
                        Toast.makeText(requireContext(), "Đã cập nhật: " + options[which], Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        // Clear all data
        view.findViewById(R.id.btn_clear_data).setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("⚠️ Xóa tất cả dữ liệu")
                    .setMessage("Tất cả công việc, danh mục và dữ liệu sẽ bị xóa vĩnh viễn. Hành động này không thể hoàn tác!")
                    .setPositiveButton("Xóa hết", (dialog, which) -> {
                        viewModel.getRepository().deleteAllData();
                        Toast.makeText(requireContext(), "Đã xóa tất cả dữ liệu", Toast.LENGTH_LONG).show();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        // App info
        view.findViewById(R.id.btn_about).setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Task Manager")
                    .setMessage("Phiên bản: 1.0\n\nỨng dụng quản lý lịch trình cá nhân.\n\nPhát triển bằng Java + Room + MVVM\n\n© 2024")
                    .setPositiveButton("OK", null)
                    .show();
        });
    }
}
