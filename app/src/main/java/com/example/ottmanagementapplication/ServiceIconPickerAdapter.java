package com.example.ottmanagementapplication;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class ServiceIconPickerAdapter extends RecyclerView.Adapter<ServiceIconPickerAdapter.IconOptionViewHolder> {

    public interface OnIconOptionSelectedListener {
        void onIconSelected(@NonNull ServiceIconOption option);
    }

    private final List<ServiceIconOption> options;
    @DrawableRes
    private final int currentSelectedIconResId;
    private final OnIconOptionSelectedListener listener;

    public ServiceIconPickerAdapter(@NonNull List<ServiceIconOption> options,
                                    @DrawableRes int currentSelectedIconResId,
                                    @NonNull OnIconOptionSelectedListener listener) {
        this.options = options;
        this.currentSelectedIconResId = currentSelectedIconResId;
        this.listener = listener;
    }

    @NonNull
    @Override
    public IconOptionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service_icon_option, parent, false);
        return new IconOptionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IconOptionViewHolder holder, int position) {
        ServiceIconOption option = options.get(position);
        boolean isSelected = option.getIconResId() == currentSelectedIconResId;

        holder.ivIcon.setImageResource(option.getIconResId());
        holder.tvName.setText(option.getDefaultName());

        // 현재 선택된 기본 아이콘 강조 테두리 표시
        holder.cardIcon.setStrokeColor(isSelected
                ? Color.parseColor("#232A5C")
                : Color.parseColor("#E5E8EB"));
        holder.cardIcon.setStrokeWidth(dpToPx(holder.itemView, isSelected ? 2 : 1));
        holder.tvName.setTextColor(isSelected
                ? Color.parseColor("#232A5C")
                : Color.parseColor("#333D4B"));

        holder.itemView.setOnClickListener(v -> listener.onIconSelected(option));
    }

    @Override
    public int getItemCount() {
        return options.size();
    }

    private int dpToPx(View view, int dp) {
        return Math.round(dp * view.getResources().getDisplayMetrics().density);
    }

    static class IconOptionViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView cardIcon;
        final ImageView ivIcon;
        final TextView tvName;

        IconOptionViewHolder(@NonNull View itemView) {
            super(itemView);
            cardIcon = itemView.findViewById(R.id.card_option_icon);
            ivIcon = itemView.findViewById(R.id.iv_option_service_icon);
            tvName = itemView.findViewById(R.id.tv_option_service_name);
        }
    }
}