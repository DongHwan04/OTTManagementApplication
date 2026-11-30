package com.example.ottmanagementapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MusicTopIconAdapter extends RecyclerView.Adapter<MusicTopIconAdapter.IconViewHolder> {

    public interface OnMusicIconClickListener {
        // 선택된 경우 해당 아이템 전달, 같은 아이콘 재클릭으로 해제된 경우 null 전달
        void onMusicIconSelected(@Nullable MusicServiceStat selectedStat);
    }

    private final List<MusicServiceStat> items = new ArrayList<>();
    private final OnMusicIconClickListener listener;
    private int selectedPosition = RecyclerView.NO_POSITION;

    public MusicTopIconAdapter(OnMusicIconClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<MusicServiceStat> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        selectedPosition = RecyclerView.NO_POSITION;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public IconViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.layout_states_icons_top, parent, false);
        return new IconViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IconViewHolder holder, int position) {
        MusicServiceStat item = items.get(position);
        if (holder.ivIcon != null) {
            holder.ivIcon.setImageResource(item.getIconResId());
        }

        // 선택된 아이콘이 있을 때 비선택 아이콘을 연하게 표시해 상태 구분
        boolean isHighlighted = (selectedPosition == RecyclerView.NO_POSITION)
                || (selectedPosition == position);
        holder.itemView.setAlpha(isHighlighted ? 1.0f : 0.4f);

        holder.itemView.setOnClickListener(v -> {
            int adapterPos = holder.getAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;

            if (selectedPosition == adapterPos) {
                selectedPosition = RecyclerView.NO_POSITION;
                notifyDataSetChanged();
                if (listener != null) listener.onMusicIconSelected(null);
            } else {
                selectedPosition = adapterPos;
                notifyDataSetChanged();
                if (listener != null) listener.onMusicIconSelected(items.get(adapterPos));
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class IconViewHolder extends RecyclerView.ViewHolder {
        @Nullable
        final ImageView ivIcon;

        IconViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = findFirstImageView(itemView);
        }

        @Nullable
        private static ImageView findFirstImageView(View root) {
            if (root instanceof ImageView) {
                return (ImageView) root;
            }
            if (root instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) root;
                for (int i = 0; i < group.getChildCount(); i++) {
                    ImageView found = findFirstImageView(group.getChildAt(i));
                    if (found != null) return found;
                }
            }
            return null;
        }
    }
}