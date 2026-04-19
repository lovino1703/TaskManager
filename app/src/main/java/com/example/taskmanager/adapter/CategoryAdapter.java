package com.example.taskmanager.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmanager.R;
import com.example.taskmanager.model.Category;

public class CategoryAdapter extends ListAdapter<Category, CategoryAdapter.CategoryViewHolder> {

    private final OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
        void onCategoryEdit(Category category);
        void onCategoryDelete(Category category);
    }

    public CategoryAdapter(OnCategoryClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Category> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Category>() {
                @Override
                public boolean areItemsTheSame(@NonNull Category oldItem, @NonNull Category newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Category oldItem, @NonNull Category newItem) {
                    return oldItem.getName().equals(newItem.getName()) &&
                            oldItem.getColorHex().equals(newItem.getColorHex());
                }
            };

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final CardView cardView;
        private final View colorIndicator;
        private final TextView tvIcon;
        private final TextView tvName;
        private final ImageButton btnEdit;
        private final ImageButton btnDelete;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_category);
            colorIndicator = itemView.findViewById(R.id.view_category_color);
            tvIcon = itemView.findViewById(R.id.tv_category_icon);
            tvName = itemView.findViewById(R.id.tv_category_name);
            btnEdit = itemView.findViewById(R.id.btn_edit_category);
            btnDelete = itemView.findViewById(R.id.btn_delete_category);
        }

        void bind(Category category) {
            tvName.setText(category.getName());
            tvIcon.setText(category.getIcon() != null ? category.getIcon() : "📁");

            try {
                colorIndicator.setBackgroundColor(Color.parseColor(category.getColorHex()));
            } catch (Exception e) {
                colorIndicator.setBackgroundColor(Color.GRAY);
            }

            cardView.setOnClickListener(v -> {
                if (listener != null) listener.onCategoryClick(category);
            });

            btnEdit.setOnClickListener(v -> {
                if (listener != null) listener.onCategoryEdit(category);
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onCategoryDelete(category);
            });
        }
    }
}
