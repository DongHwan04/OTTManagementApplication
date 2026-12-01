package com.example.ottmanagementapplication;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StatsChartPagerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_DONUT = 0;
    private static final int TYPE_BAR = 1;

    private final List<SubscriptionStatItem> items = new ArrayList<>();
    private final NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.KOREA);
    private float[] efficiencyDeltas = {24f, -36f, -20f, 42f};

    public void submitData(List<SubscriptionStatItem> newItems, float[] monthDeltas) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        if (monthDeltas != null && monthDeltas.length == 4) {
            this.efficiencyDeltas = monthDeltas;
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return position == 0 ? TYPE_DONUT : TYPE_BAR;
    }

    @Override
    public int getItemCount() {
        return 4;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_DONUT) {
            View view = inflater.inflate(R.layout.item_chart_donut_page, parent, false);
            return new DonutViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_chart_bar_page, parent, false);
            return new BarViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof DonutViewHolder) {
            bindDonutPage((DonutViewHolder) holder);
        } else if (holder instanceof BarViewHolder) {
            bindBarPage((BarViewHolder) holder, position);
        }
    }

    private void bindDonutPage(DonutViewHolder holder) {
        List<Integer> colors = new ArrayList<>();
        List<Float> priceRatios = new ArrayList<>();
        List<Float> effRatios = new ArrayList<>();

        int totalFee = 0;
        int effSum = 0;
        for (SubscriptionStatItem item : items) {
            totalFee += item.getMonthlyFeeKrw();
            effSum += item.getEfficiencyKrwPerHour();
        }

        float totalInverseEff = 0f;
        float[] inverseEffs = new float[items.size()];
        for (int i = 0; i < items.size(); i++) {
            int eff = Math.max(items.get(i).getEfficiencyKrwPerHour(), 1);
            inverseEffs[i] = 100000f / eff;
            totalInverseEff += inverseEffs[i];
        }

        holder.legendContainer.removeAllViews();
        Context context = holder.itemView.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);

        // 한 줄에 최대 3개씩 중앙 정렬된 가로 행으로 컬러 뱃지 배치
        LinearLayout currentRow = null;
        int itemsPerRow = 3;

        for (int i = 0; i < items.size(); i++) {
            SubscriptionStatItem item = items.get(i);
            float pricePercent = totalFee > 0 ? (item.getMonthlyFeeKrw() * 100f / totalFee) : 0f;
            float effPercent = totalInverseEff > 0f ? (inverseEffs[i] * 100f / totalInverseEff) : 0f;

            colors.add(item.getMainChartColor());
            priceRatios.add(pricePercent);
            effRatios.add(effPercent);

            if (i % itemsPerRow == 0) {
                currentRow = new LinearLayout(context);
                currentRow.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                ));
                currentRow.setGravity(Gravity.CENTER);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                holder.legendContainer.addView(currentRow);
            }

            View chip = inflater.inflate(R.layout.item_donut_legend_row, currentRow, false);
            View dot = chip.findViewById(R.id.view_legend_color_dot);
            TextView tvName = chip.findViewById(R.id.tv_legend_service_name);

            ViewCompat.setBackgroundTintList(dot, ColorStateList.valueOf(item.getMainChartColor()));
            tvName.setText(item.getName());

            if (currentRow != null) {
                currentRow.addView(chip);
            }
        }

        int avgEff = items.isEmpty() ? 0 : Math.round((float) effSum / items.size());
        holder.donutChartView.setChartData(
                colors,
                priceRatios,
                effRatios,
                "평균 효율",
                numberFormat.format(avgEff),
                "KRW / h"
        );
    }

    private void bindBarPage(BarViewHolder holder, int position) {
        if (position == 2) {
            holder.stackedChartView.setVisibility(View.GONE);
            holder.deltaChartView.setVisibility(View.VISIBLE);
            holder.deltaChartView.setDeltas(efficiencyDeltas);
            return;
        }

        holder.deltaChartView.setVisibility(View.GONE);
        holder.stackedChartView.setVisibility(View.VISIBLE);

        List<Integer> colors = new ArrayList<>();
        float[][] stacks = new float[4][items.size()];

        for (int s = 0; s < items.size(); s++) {
            SubscriptionStatItem item = items.get(s);
            colors.add(item.getMainChartColor());
            float[] series = (position == 1)
                    ? item.getMonthlyUsageHours()
                    : item.getMonthlyEfficiencies();

            for (int m = 0; m < 4; m++) {
                stacks[m][s] = (series != null && m < series.length) ? series[m] : 0f;
            }
        }

        float maxTotal = 0f;
        for (int m = 0; m < 4; m++) {
            float sum = 0f;
            for (float v : stacks[m]) sum += v;
            if (sum > maxTotal) maxTotal = sum;
        }
        float scaleTop = maxTotal <= 100f ? 100f : (float) (Math.ceil(maxTotal / 50.0) * 50.0);

        holder.stackedChartView.setChartData(colors, stacks, scaleTop);
    }

    static class DonutViewHolder extends RecyclerView.ViewHolder {
        final DonutDualChartView donutChartView;
        final LinearLayout legendContainer;

        DonutViewHolder(@NonNull View itemView) {
            super(itemView);
            donutChartView = itemView.findViewById(R.id.view_donut_dual_chart);
            legendContainer = itemView.findViewById(R.id.ll_donut_legend_container);
        }
    }

    static class BarViewHolder extends RecyclerView.ViewHolder {
        final StackedMonthBarChartView stackedChartView;
        final EfficiencyDeltaBarChartView deltaChartView;

        BarViewHolder(@NonNull View itemView) {
            super(itemView);
            stackedChartView = itemView.findViewById(R.id.view_stacked_month_chart);
            deltaChartView = itemView.findViewById(R.id.view_delta_month_chart);
        }
    }
}