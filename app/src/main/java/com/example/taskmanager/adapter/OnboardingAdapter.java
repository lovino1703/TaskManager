package com.example.taskmanager.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmanager.R;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder> {

    private final int[] titles;
    private final int[] descriptions;
    private final int[] icons;

    public OnboardingAdapter() {
        this.titles = new int[]{
                R.string.onboarding_title_1,
                R.string.onboarding_title_2,
                R.string.onboarding_title_3
        };
        this.descriptions = new int[]{
                R.string.onboarding_desc_1,
                R.string.onboarding_desc_2,
                R.string.onboarding_desc_3
        };
        this.icons = new int[]{
                R.drawable.ic_onboarding_tasks,
                R.drawable.ic_onboarding_calendar,
                R.drawable.ic_onboarding_stats
        };
    }

    @NonNull
    @Override
    public OnboardingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_onboarding, parent, false);
        return new OnboardingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OnboardingViewHolder holder, int position) {
        holder.tvTitle.setText(titles[position]);
        holder.tvDescription.setText(descriptions[position]);
        holder.ivIcon.setImageResource(icons[position]);
    }

    @Override
    public int getItemCount() {
        return titles.length;
    }

    static class OnboardingViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final TextView tvTitle;
        final TextView tvDescription;

        OnboardingViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_onboarding_icon);
            tvTitle = itemView.findViewById(R.id.tv_onboarding_title);
            tvDescription = itemView.findViewById(R.id.tv_onboarding_description);
        }
    }
}
