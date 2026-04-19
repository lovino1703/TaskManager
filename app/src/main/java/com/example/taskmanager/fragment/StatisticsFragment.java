package com.example.taskmanager.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.taskmanager.R;
import com.example.taskmanager.database.AppDatabase;
import com.example.taskmanager.utils.DateUtils;
import com.example.taskmanager.viewmodel.TaskViewModel;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class StatisticsFragment extends Fragment {

    private TaskViewModel viewModel;
    private PieChart pieChart;
    private BarChart barChart;
    private TextView tvTotalTasks;
    private TextView tvCompletedTasks;
    private TextView tvPendingTasks;
    private TextView tvOverdueTasks;
    private TextView tvCompletionRate;
    private ChipGroup chipGroupPeriod;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        initViews(view);
        setupPieChart();
        setupBarChart();
        setupPeriodFilter();
        loadStatistics();
    }

    private void initViews(View view) {
        pieChart = view.findViewById(R.id.pie_chart);
        barChart = view.findViewById(R.id.bar_chart);
        tvTotalTasks = view.findViewById(R.id.tv_stat_total);
        tvCompletedTasks = view.findViewById(R.id.tv_stat_completed);
        tvPendingTasks = view.findViewById(R.id.tv_stat_pending);
        tvOverdueTasks = view.findViewById(R.id.tv_stat_overdue);
        tvCompletionRate = view.findViewById(R.id.tv_completion_rate);
        chipGroupPeriod = view.findViewById(R.id.chip_group_period);
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setHoleRadius(45f);
        pieChart.setTransparentCircleRadius(50f);
        pieChart.setDrawEntryLabels(false);
        pieChart.setRotationEnabled(true);

        Legend legend = pieChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setTextSize(12f);
    }

    private void setupBarChart() {
        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.setDrawBarShadow(false);
        barChart.setFitBars(true);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisRight().setEnabled(false);

        Legend legend = barChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
    }

    private void setupPeriodFilter() {
        chipGroupPeriod.setOnCheckedStateChangeListener((group, checkedIds) -> {
            loadStatistics();
        });
    }

    private void loadStatistics() {
        AppDatabase.databaseExecutor.execute(() -> {
            int completed = viewModel.getRepository().getCompletedCountSync();
            int pending = viewModel.getRepository().getPendingCountSync();
            int overdue = viewModel.getRepository().getOverdueCountSync(System.currentTimeMillis());
            int total = completed + pending;

            requireActivity().runOnUiThread(() -> {
                tvTotalTasks.setText(String.valueOf(total));
                tvCompletedTasks.setText(String.valueOf(completed));
                tvPendingTasks.setText(String.valueOf(pending));
                tvOverdueTasks.setText(String.valueOf(overdue));

                float rate = total > 0 ? (completed * 100f / total) : 0;
                tvCompletionRate.setText(String.format(Locale.getDefault(), "%.0f%%", rate));

                updatePieChart(completed, pending, overdue);
                updateBarChart();
            });
        });
    }

    private void updatePieChart(int completed, int pending, int overdue) {
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        if (completed > 0) {
            entries.add(new PieEntry(completed, "Hoàn thành"));
            colors.add(Color.parseColor("#4CAF50"));
        }
        if (pending > 0) {
            entries.add(new PieEntry(pending, "Đang làm"));
            colors.add(Color.parseColor("#FF9800"));
        }
        if (overdue > 0) {
            entries.add(new PieEntry(overdue, "Quá hạn"));
            colors.add(Color.parseColor("#F44336"));
        }

        if (entries.isEmpty()) {
            entries.add(new PieEntry(1, "Chưa có dữ liệu"));
            colors.add(Color.LTGRAY);
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setValueTextSize(14f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueFormatter(new PercentFormatter(pieChart));
        dataSet.setSliceSpace(2f);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.setCenterText("Tổng quan\ncông việc");
        pieChart.setCenterTextSize(14f);
        pieChart.animateY(800);
        pieChart.invalidate();
    }

    private void updateBarChart() {
        AppDatabase.databaseExecutor.execute(() -> {
            List<BarEntry> completedEntries = new ArrayList<>();
            List<BarEntry> createdEntries = new ArrayList<>();
            List<String> labels = new ArrayList<>();

            Calendar cal = Calendar.getInstance();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM", Locale.getDefault());

            // Last 7 days
            for (int i = 6; i >= 0; i--) {
                Calendar dayCal = (Calendar) cal.clone();
                dayCal.add(Calendar.DAY_OF_MONTH, -i);
                dayCal.set(Calendar.HOUR_OF_DAY, 0);
                dayCal.set(Calendar.MINUTE, 0);
                dayCal.set(Calendar.SECOND, 0);
                dayCal.set(Calendar.MILLISECOND, 0);
                long startOfDay = dayCal.getTimeInMillis();

                dayCal.add(Calendar.DAY_OF_MONTH, 1);
                long endOfDay = dayCal.getTimeInMillis();

                int completedCount = viewModel.getRepository().getCompletedCountSinceSync(startOfDay);
                int previousCompleted = 0;
                if (i < 6) {
                    Calendar prevCal = (Calendar) cal.clone();
                    prevCal.add(Calendar.DAY_OF_MONTH, -(i + 1));
                    prevCal.set(Calendar.HOUR_OF_DAY, 0);
                    prevCal.set(Calendar.MINUTE, 0);
                    prevCal.set(Calendar.SECOND, 0);
                    prevCal.set(Calendar.MILLISECOND, 0);
                    previousCompleted = viewModel.getRepository().getCompletedCountSinceSync(prevCal.getTimeInMillis());
                }

                int dayCompleted = completedCount - previousCompleted;
                if (dayCompleted < 0) dayCompleted = 0;

                int idx = 6 - i;
                completedEntries.add(new BarEntry(idx, Math.max(0, dayCompleted)));

                dayCal.add(Calendar.DAY_OF_MONTH, -1);
                labels.add(sdf.format(dayCal.getTime()));
            }

            requireActivity().runOnUiThread(() -> {
                BarDataSet completedSet = new BarDataSet(completedEntries, "Hoàn thành");
                completedSet.setColor(Color.parseColor("#4CAF50"));
                completedSet.setValueTextSize(10f);

                BarData barData = new BarData(completedSet);
                barData.setBarWidth(0.5f);

                barChart.setData(barData);
                barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
                barChart.getXAxis().setLabelCount(labels.size());
                barChart.animateY(800);
                barChart.invalidate();
            });
        });
    }
}
