package com.example.taskmanager.adapter;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmanager.R;
import com.example.taskmanager.model.SubTask;

public class SubTaskAdapter extends ListAdapter<SubTask, SubTaskAdapter.SubTaskViewHolder> {

    private final OnSubTaskListener listener;

    public interface OnSubTaskListener {
        void onSubTaskCheckChanged(SubTask subTask, boolean isChecked);
        void onSubTaskDelete(SubTask subTask);
    }

    public SubTaskAdapter(OnSubTaskListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<SubTask> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<SubTask>() {
                @Override
                public boolean areItemsTheSame(@NonNull SubTask oldItem, @NonNull SubTask newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull SubTask oldItem, @NonNull SubTask newItem) {
                    return oldItem.getTitle().equals(newItem.getTitle()) &&
                            oldItem.isCompleted() == newItem.isCompleted();
                }
            };

    @NonNull
    @Override
    public SubTaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subtask, parent, false);
        return new SubTaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubTaskViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class SubTaskViewHolder extends RecyclerView.ViewHolder {
        private final CheckBox cbSubTask;
        private final TextView tvSubTaskTitle;
        private final ImageButton btnDelete;

        SubTaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbSubTask = itemView.findViewById(R.id.cb_subtask);
            tvSubTaskTitle = itemView.findViewById(R.id.tv_subtask_title);
            btnDelete = itemView.findViewById(R.id.btn_delete_subtask);
        }

        void bind(SubTask subTask) {
            tvSubTaskTitle.setText(subTask.getTitle());

            cbSubTask.setOnCheckedChangeListener(null);
            cbSubTask.setChecked(subTask.isCompleted());

            if (subTask.isCompleted()) {
                tvSubTaskTitle.setPaintFlags(tvSubTaskTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvSubTaskTitle.setAlpha(0.5f);
            } else {
                tvSubTaskTitle.setPaintFlags(tvSubTaskTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                tvSubTaskTitle.setAlpha(1.0f);
            }

            cbSubTask.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) listener.onSubTaskCheckChanged(subTask, isChecked);
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onSubTaskDelete(subTask);
            });
        }
    }
}
