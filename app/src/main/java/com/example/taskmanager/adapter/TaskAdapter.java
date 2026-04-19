package com.example.taskmanager.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmanager.R;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.utils.DateUtils;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.TaskViewHolder> {

    private final OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
        void onTaskCheckChanged(Task task, boolean isChecked);
        void onTaskLongClick(Task task);
    }

    public TaskAdapter(OnTaskClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Task> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Task>() {
                @Override
                public boolean areItemsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
                    return oldItem.getTitle().equals(newItem.getTitle()) &&
                            oldItem.isCompleted() == newItem.isCompleted() &&
                            oldItem.getPriority() == newItem.getPriority() &&
                            oldItem.getDueDate() == newItem.getDueDate() &&
                            oldItem.getStatus() == newItem.getStatus();
                }
            };

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = getItem(position);
        holder.bind(task);
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final CardView cardView;
        private final CheckBox cbComplete;
        private final TextView tvTitle;
        private final TextView tvDescription;
        private final TextView tvDueDate;
        private final TextView tvPriority;
        private final View priorityIndicator;
        private final ImageView ivRecurring;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_task);
            cbComplete = itemView.findViewById(R.id.cb_complete);
            tvTitle = itemView.findViewById(R.id.tv_task_title);
            tvDescription = itemView.findViewById(R.id.tv_task_description);
            tvDueDate = itemView.findViewById(R.id.tv_due_date);
            tvPriority = itemView.findViewById(R.id.tv_priority);
            priorityIndicator = itemView.findViewById(R.id.view_priority_indicator);
            ivRecurring = itemView.findViewById(R.id.iv_recurring);
        }

        void bind(Task task) {
            tvTitle.setText(task.getTitle());

            // Description
            if (task.getDescription() != null && !task.getDescription().isEmpty()) {
                tvDescription.setText(task.getDescription());
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }

            // Due date
            if (task.getDueDate() > 0) {
                tvDueDate.setText(DateUtils.getRelativeDate(task.getDueDate()));
                tvDueDate.setVisibility(View.VISIBLE);

                // Color overdue dates red
                if (task.isOverdue() && !task.isCompleted()) {
                    tvDueDate.setTextColor(Color.parseColor("#F44336"));
                } else {
                    tvDueDate.setTextColor(Color.parseColor("#757575"));
                }
            } else {
                tvDueDate.setVisibility(View.GONE);
            }

            // Priority indicator
            switch (task.getPriority()) {
                case 2: // High
                    priorityIndicator.setBackgroundColor(Color.parseColor("#F44336"));
                    tvPriority.setText("Cao");
                    tvPriority.setTextColor(Color.parseColor("#F44336"));
                    break;
                case 1: // Medium
                    priorityIndicator.setBackgroundColor(Color.parseColor("#FF9800"));
                    tvPriority.setText("TB");
                    tvPriority.setTextColor(Color.parseColor("#FF9800"));
                    break;
                case 0: // Low
                    priorityIndicator.setBackgroundColor(Color.parseColor("#4CAF50"));
                    tvPriority.setText("Thấp");
                    tvPriority.setTextColor(Color.parseColor("#4CAF50"));
                    break;
            }

            // Completed state
            cbComplete.setOnCheckedChangeListener(null);
            cbComplete.setChecked(task.isCompleted());

            if (task.isCompleted()) {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvTitle.setAlpha(0.5f);
                cardView.setAlpha(0.7f);
            } else {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                tvTitle.setAlpha(1.0f);
                cardView.setAlpha(1.0f);
            }

            // Recurring icon
            if (task.getRecurringType() > 0) {
                ivRecurring.setVisibility(View.VISIBLE);
            } else {
                ivRecurring.setVisibility(View.GONE);
            }

            // Click listeners
            cbComplete.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onTaskCheckChanged(task, isChecked);
                }
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTaskClick(task);
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onTaskLongClick(task);
                }
                return true;
            });
        }
    }
}
