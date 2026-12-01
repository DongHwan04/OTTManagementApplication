package com.example.ottmanagementapplication;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StatsSummaryServiceAdapter extends RecyclerView.Adapter<StatsSummaryServiceAdapter.ServiceRowViewHolder> {

    private final List<SubscriptionStatItem> items = new ArrayList<>();
    private final NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.KOREA);

    private boolean isEfficiencyMode = false;
    private int maxMetricValue = 1;

    public void submitList(List<SubscriptionStatItem> newItems, boolean efficiencyMode) {
        this.isEfficiencyMode = efficiencyMode;
        items.clear();
        maxMetricValue = 1;

        if (newItems != null) {
            items.addAll(newItems);
            for (SubscriptionStatItem item : newItems) {
                int metric = efficiencyMode
                        ? item.getEfficiencyKrwPerHour()
                        : item.getMonthlyFeeKrw();
                if (metric > maxMetricValue) {
                    maxMetricValue = metric;
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ServiceRowViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_stats_summary_service, parent, false);
        return new ServiceRowViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceRowViewHolder holder, int position) {
        SubscriptionStatItem item = items.get(position);
        holder.ivIcon.setImageResource(item.getIconResId());
        holder.tvName.setText(item.getName());

        int currentValue = isEfficiencyMode
                ? item.getEfficiencyKrwPerHour()
                : item.getMonthlyFeeKrw();
        String unitText = isEfficiencyMode ? " KRW/h" : " KRW";
        int unitColor = isEfficiencyMode
                ? Color.parseColor("#48B84E")
                : Color.parseColor("#8B95A1");

        String formattedNumber = numberFormat.format(currentValue);
        SpannableString spannable = new SpannableString(formattedNumber + unitText);
        spannable.setSpan(
                new ForegroundColorSpan(unitColor),
                formattedNumber.length(),
                spannable.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        spannable.setSpan(
                new RelativeSizeSpan(0.8f),
                formattedNumber.length(),
                spannable.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        holder.tvPrice.setText(spannable);

        int ratio = Math.max(12, Math.round((currentValue * 100f) / maxMetricValue));
        holder.progressBar.setProgress(0);
        holder.progressBar.setProgress(ratio);
        holder.progressBar.setProgressTintList(ColorStateList.valueOf(item.getMainChartColor()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ServiceRowViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final ProgressBar progressBar;
        final TextView tvName;
        final TextView tvPrice;

        ServiceRowViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_summary_service_icon);
            progressBar = itemView.findViewById(R.id.progress_summary_service_bar);
            tvName = itemView.findViewById(R.id.tv_summary_service_name);
            tvPrice = itemView.findViewById(R.id.tv_summary_service_price);
        }
    }
}